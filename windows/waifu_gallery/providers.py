from concurrent.futures import ThreadPoolExecutor, as_completed
from collections import deque
from dataclasses import replace
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import logging
from pathlib import Path
import random
import hashlib
import secrets
import threading
import time
import xml.etree.ElementTree as ET
from urllib.parse import urlparse

import requests
from requests.adapters import HTTPAdapter
from urllib3.util.retry import Retry

from .models import ImagePost, SearchPage
from .doh import set_doh_enabled


_LOGGER = logging.getLogger(__name__)


class ProviderError(RuntimeError):
    pass


class DownloadCancelled(RuntimeError):
    pass


PROVIDERS = ("Danbooru", "yande.re", "Gelbooru", "Rule34.xxx")
MALE_TAGS = frozenset({"1boy", "2boys", "3boys", "4boys", "5boys", "6+boys", "male_focus", "male_only"})
SFW_BLOCK_TAGS = frozenset({
    "anal", "blowjob", "cum", "cum_in_pussy", "cum_on_body", "cum_on_face",
    "cumshot", "ejaculation", "explicit", "fellatio", "genital", "hentai",
    "intercourse", "masturbation", "naked", "nipple", "nipples", "nudity",
    "nude", "oral", "penis", "pussy", "sex", "sex_toy", "uncensored",
    "vagina", "vaginal", "vaginal_penetration",
})
GORE_BLOCK_TAGS = frozenset({
    "amputation", "blood", "blood_from_mouth", "blood_on_clothes", "blood_on_face",
    "blood_splatter", "bleeding", "body_horror", "decapitation", "dismembered",
    "dismemberment", "disembowelment", "evisceration", "exposed_organs", "gore",
    "guro", "intestines", "mutilation", "open_wound", "organs", "severed_arm",
    "severed_foot", "severed_hand", "severed_head", "severed_leg", "wound",
})
AI_GENERATED_BLOCK_TAGS = frozenset({
    "ai-generated", "ai_generated", "ai-assisted", "ai_assisted",
})
VIDEO_EXTENSIONS = frozenset({".mp4", ".m4v", ".webm", ".mov", ".mkv", ".avi"})
NSFW_RATING_TAGS = {
    "q_e": ("q", "e"),
    "q": ("q",),
    "e": ("e",),
}
_RANDOM_HISTORY: dict[tuple[str, str, str, str], deque[str]] = {}
_RANDOM_HISTORY_LOCK = threading.Lock()
_PREVIEW_HOST_FAILURES: dict[str, tuple[float, str]] = {}
_PREVIEW_HOST_FAILURES_LOCK = threading.Lock()
_PREVIEW_HOST_FAILURE_TTL = 10.0
# The initial segment is about four to five seconds for typical 25-30 Mbps
# clips. The remainder is streamed directly to Qt as it is requested.
VIDEO_PREBUFFER_BYTES = 16 * 1024 * 1024
VIDEO_SEEK_PREBUFFER_BYTES = 512 * 1024


class VideoStreamProxy:
    """Local range-capable HTTP bridge that streams a provider URL via requests."""

    def __init__(self, catalog: "BooruCatalog", post: ImagePost, remote_url: str | None = None) -> None:
        self._closed = False
        self._active_responses = set()
        self._responses_lock = threading.Lock()
        token = secrets.token_urlsafe(24)
        remote_url = remote_url or post.image_url
        catalog_ref = catalog
        prebuffer_bytes = VIDEO_PREBUFFER_BYTES

        class Handler(BaseHTTPRequestHandler):
            protocol_version = "HTTP/1.0"

            def log_message(self, _format, *_args):
                return

            def _is_authorized_path(self) -> bool:
                return self.path.partition("?")[0] == f"/{token}"

            def _request_headers(self) -> dict[str, str]:
                headers = catalog_ref._image_headers(remote_url)
                headers.update({"Accept": "*/*", "Accept-Encoding": "identity"})
                requested_range = self.headers.get("Range")
                if requested_range:
                    headers["Range"] = requested_range
                if self.headers.get("If-Range"):
                    headers["If-Range"] = self.headers["If-Range"]
                return headers

            def do_HEAD(self):
                if not self._is_authorized_path():
                    self.send_error(404)
                    return
                try:
                    response = catalog_ref._session().head(
                        remote_url, headers=self._request_headers(), timeout=(8, 30),
                    )
                    with proxy_ref._responses_lock:
                        proxy_ref._active_responses.add(response)
                    self.send_response(response.status_code)
                    for name in ("Content-Type", "Content-Length", "Content-Range", "Accept-Ranges"):
                        if name in response.headers:
                            self.send_header(name, response.headers[name])
                    self.send_header("Connection", "close")
                    self.end_headers()
                except requests.RequestException:
                    self.send_error(502, "Provider stream unavailable")
                finally:
                    if "response" in locals():
                        with proxy_ref._responses_lock:
                            proxy_ref._active_responses.discard(response)
                        response.close()

            def do_GET(self):
                if not self._is_authorized_path():
                    self.send_error(404)
                    return
                response = None
                headers_sent = False
                try:
                    response = catalog_ref._session().get(
                        remote_url,
                        headers=self._request_headers(),
                        timeout=(8, 90),
                        stream=True,
                    )
                    with proxy_ref._responses_lock:
                        proxy_ref._active_responses.add(response)
                    if response.status_code not in (200, 206):
                        self.send_error(response.status_code, "Provider rejected the media request")
                        return

                    total = int(response.headers.get("Content-Length", "0") or 0)
                    requested_range = self.headers.get("Range", "")
                    # Only hold the initial request long enough to build a
                    # startup buffer. Seeks should remain responsive.
                    initial_request = not requested_range or requested_range.startswith("bytes=0-")
                    target = (
                        prebuffer_bytes if initial_request else VIDEO_SEEK_PREBUFFER_BYTES
                    )
                    target = min(target, total) if total else target
                    iterator = response.iter_content(chunk_size=256 * 1024)
                    initial: list[bytes] = []
                    buffered = 0
                    while buffered < target:
                        block = next(iterator, b"")
                        if not block:
                            break
                        initial.append(block)
                        buffered += len(block)

                    self.send_response(response.status_code)
                    for name in ("Content-Type", "Content-Length", "Content-Range", "Accept-Ranges"):
                        if name in response.headers:
                            self.send_header(name, response.headers[name])
                    self.send_header("Connection", "close")
                    self.end_headers()
                    headers_sent = True
                    for block in initial:
                        self.wfile.write(block)
                    for block in iterator:
                        if block:
                            self.wfile.write(block)
                except (BrokenPipeError, ConnectionResetError, OSError):
                    # The player closes its request when the user changes media.
                    pass
                except requests.RequestException:
                    if not self.wfile.closed and not headers_sent:
                        try:
                            self.send_error(502, "Provider stream interrupted")
                        except OSError:
                            pass
                finally:
                    if response is not None:
                        with proxy_ref._responses_lock:
                            proxy_ref._active_responses.discard(response)
                        response.close()

        proxy_ref = self

        class LocalStreamServer(ThreadingHTTPServer):
            daemon_threads = True
            block_on_close = False
            allow_reuse_address = True

        self._server = LocalStreamServer(("127.0.0.1", 0), Handler)
        self.url = f"http://127.0.0.1:{self._server.server_port}/{token}"
        self._thread = threading.Thread(target=self._server.serve_forever, daemon=True)
        self._thread.start()

    def close(self) -> None:
        if self._closed:
            return
        self._closed = True
        # Closing upstream responses interrupts a pending read immediately,
        # so changing videos cannot keep downloading the previous clip.
        with self._responses_lock:
            responses, self._active_responses = self._active_responses, set()
        for response in responses:
            response.close()

        def stop_server() -> None:
            self._server.shutdown()
            self._server.server_close()

        threading.Thread(target=stop_server, daemon=True).start()


class BooruCatalog:
    """Small API client written for Waifu Gallery's own data model."""

    def __init__(
        self,
        credentials: tuple[str, str] = ("", ""),
        exclude_male: bool = True,
        use_doh: bool = False,
        rule34_credentials: tuple[str, str] = ("", ""),
        filter_gore: bool = True,
        custom_block_tags: tuple[str, ...] = (),
        media_filter: str = "image",
        doh_endpoint: str | None = None,
        parent_max_rating: str | None = None,
        parent_allowed_tags: tuple[str, ...] = (),
        filter_ai_generated: bool = False,
        nsfw_rating: str = "q_e",
    ) -> None:
        self.user_id, self.api_key = credentials
        self.rule34_user_id, self.rule34_api_key = rule34_credentials
        self.exclude_male = exclude_male
        self.use_doh = use_doh
        self.filter_gore = filter_gore
        self.filter_ai_generated = filter_ai_generated
        self.nsfw_rating = nsfw_rating if nsfw_rating in NSFW_RATING_TAGS else "q_e"
        block_tag_values = (custom_block_tags,) if isinstance(custom_block_tags, str) else custom_block_tags
        self.custom_block_tags = frozenset(
            tag.strip().casefold().replace(" ", "_")
            for value in block_tag_values
            for tag in str(value).replace(",", " ").split()
            if tag.strip()
        )
        self.media_filter = media_filter if media_filter in {"image", "video", "png", "all"} else "image"
        self.parent_max_rating = (
            parent_max_rating if parent_max_rating in {"s", "q", "e"}
            else ("s" if parent_max_rating is not None else None)
        )
        allowed_tag_values = (parent_allowed_tags,) if isinstance(parent_allowed_tags, str) else parent_allowed_tags
        self.parent_allowed_tags = frozenset(
            tag.strip().casefold().replace(" ", "_")
            for value in allowed_tag_values
            for tag in str(value).split(",")
            if tag.strip()
        )
        self._sessions = threading.local()
        self.doh_endpoint = doh_endpoint
        set_doh_enabled(self.use_doh, self.doh_endpoint)

    def search(self, query: str, rating: str, provider: str, page: int, page_size: int = 50) -> SearchPage:
        if provider not in (*PROVIDERS, "All"):
            raise ProviderError(f"Unknown provider: {provider}")
        available = self._available_providers()
        if provider == "Gelbooru" and "Gelbooru" not in available:
            raise ProviderError("Gelbooru needs your user ID and API key. Add them in Settings.")
        if provider == "Rule34.xxx" and "Rule34.xxx" not in available:
            raise ProviderError("Rule34.xxx needs your user ID and API key. Add them in Settings.")
        if provider == "All":
            return self._search_all(query, rating, available, page, page_size)

        # A manually selected provider stays selected. Cross-provider fallback
        # belongs to All so results never unexpectedly come from another board.
        posts, has_more = self._search_provider(provider, query, rating, page, page_size)
        return SearchPage(tuple(posts[:page_size]), has_more)

    def _available_providers(self) -> list[str]:
        available = ["yande.re"]
        if self.user_id and self.api_key:
            available.append("Gelbooru")
        if self.rule34_user_id and self.rule34_api_key:
            available.append("Rule34.xxx")
        available.append("Danbooru")
        return available

    def suggest_tags(self, query: str, provider: str, limit: int = 12) -> list[str]:
        if provider not in (*PROVIDERS, "All"):
            raise ProviderError(f"Unknown provider: {provider}")
        prefix = query.strip().replace(" ", "_").casefold()
        if len(prefix) < 2:
            return []

        available = self._available_providers()
        if provider != "All" and provider not in available:
            raise ProviderError(
                f"{provider} needs valid API credentials before tag suggestions can be loaded."
            )
        targets = available if provider == "All" else [provider]
        limit = min(100, max(1, int(limit)))
        provider_limit = min(100, limit * 4)
        results: dict[str, list[tuple[str, int]]] = {}
        succeeded = False
        with ThreadPoolExecutor(max_workers=len(targets)) as executor:
            jobs = {
                executor.submit(
                    self._suggest_provider_tags, name, prefix, provider_limit
                ): name
                for name in targets
            }
            for job in as_completed(jobs):
                source = jobs[job]
                try:
                    results[source] = job.result()
                    succeeded = True
                except (ProviderError, requests.RequestException, ValueError) as error:
                    _LOGGER.debug("Tag suggestions failed for %s: %s", source, error)

        if not succeeded:
            raise ProviderError("Could not load tag suggestions from the selected provider.")

        popularity: dict[str, int] = {}
        for tags in results.values():
            for name, count in tags:
                popularity[name] = popularity.get(name, 0) + count
        return [
            name
            for name, _count in sorted(
                popularity.items(), key=lambda item: (-item[1], item[0])
            )[:limit]
        ]

    def resolve_tag_categories(
        self, posts: tuple[ImagePost, ...]
    ) -> tuple[ImagePost, ...]:
        posts_by_provider: dict[str, list[ImagePost]] = {}
        supported_providers = {"Gelbooru", "Rule34.xxx", "yande.re"}
        for post in posts:
            if (
                post.provider in supported_providers
                and (not post.character_tags or not post.series_tags)
                and post.tags
            ):
                posts_by_provider.setdefault(post.provider, []).append(post)
        if not posts_by_provider:
            return posts

        categories_by_provider: dict[str, tuple[set[str], set[str]]] = {}
        headers = {"Accept": "application/json"}
        for provider, provider_posts in posts_by_provider.items():
            tag_names = sorted({
                tag.strip().casefold().replace(" ", "_")
                for post in provider_posts
                for tag in post.tags
                if tag.strip()
            })
            character_names: set[str] = set()
            series_names: set[str] = set()
            if not tag_names:
                continue

            if provider == "yande.re":
                endpoint = "https://yande.re/tag/related.json"
                for category, category_tags in (
                    ("character", character_names),
                    ("copyright", series_names),
                ):
                    for offset in range(0, len(tag_names), 30):
                        batch = tag_names[offset:offset + 30]
                        payload = self._request_provider_json(
                            provider,
                            endpoint,
                            {"tags": " ".join(batch), "type": category},
                            headers,
                        )
                        if not isinstance(payload, dict):
                            raise ProviderError(
                                "yande.re returned an unexpected tag category response."
                            )
                        # Category-filtered related tags include each categorized
                        # input tag itself, so intersecting identifies its type.
                        for related_tags in payload.values():
                            if not isinstance(related_tags, list):
                                continue
                            for related in related_tags:
                                if not isinstance(related, (list, tuple)) or not related:
                                    continue
                                name = str(related[0]).strip().casefold()
                                if name in batch:
                                    category_tags.add(name)
            else:
                if provider == "Gelbooru":
                    credentials = (self.user_id, self.api_key)
                    endpoint = "https://gelbooru.com/index.php"
                else:
                    credentials = (
                        self.rule34_user_id,
                        self.rule34_api_key,
                    )
                    endpoint = "https://api.rule34.xxx/index.php"
                if not all(credentials):
                    continue
                for offset in range(0, len(tag_names), 80):
                    batch = tag_names[offset:offset + 80]
                    payload = self._request_provider_json(
                        provider,
                        endpoint,
                        {
                            "page": "dapi",
                            "s": "tag",
                            "q": "index",
                            "json": 1,
                            "names": " ".join(batch),
                            "limit": len(batch),
                            "user_id": credentials[0],
                            "api_key": credentials[1],
                        },
                        headers,
                    )
                    if isinstance(payload, dict):
                        entries = payload.get("tags", payload.get("tag", []))
                        if isinstance(entries, dict):
                            entries = [entries]
                    elif isinstance(payload, list):
                        entries = payload
                    else:
                        raise ProviderError(
                            f"{provider} returned an unexpected tag category response."
                        )
                    if not isinstance(entries, list):
                        raise ProviderError(
                            f"{provider} returned an unexpected tag category response."
                        )

                    for entry in entries:
                        if not isinstance(entry, dict):
                            continue
                        name = str(entry.get("name", "")).strip().casefold()
                        if name not in batch:
                            continue
                        category = str(
                            entry.get("category") or entry.get("type") or ""
                        ).casefold()
                        if category in {"4", "character"}:
                            character_names.add(name)
                        elif category in {"3", "copyright", "series"}:
                            series_names.add(name)

            categories_by_provider[provider] = (
                character_names,
                series_names,
            )

        resolved_posts = []
        for post in posts:
            categories = categories_by_provider.get(post.provider)
            if categories is None:
                resolved_posts.append(post)
                continue
            character_names, series_names = categories
            post_tags = {
                tag.strip().casefold().replace(" ", "_")
                for tag in post.tags
                if tag.strip()
            }
            resolved_posts.append(replace(
                post,
                character_tags=tuple(sorted(
                    set(post.character_tags) | (character_names & post_tags),
                    key=str.casefold,
                )),
                series_tags=tuple(sorted(
                    set(post.series_tags) | (series_names & post_tags),
                    key=str.casefold,
                )),
            ))
        return tuple(resolved_posts)

    def _suggest_provider_tags(
        self, provider: str, prefix: str, limit: int
    ) -> list[tuple[str, int]]:
        headers = {"Accept": "application/json"}
        if provider == "Danbooru":
            endpoint = "https://danbooru.donmai.us/tags.json"
            headers["Accept-Version"] = "v7"
            params = {
                "search[name_matches]": f"{prefix}*",
                "search[category]": "3,4",
                "search[hide_empty]": "true",
                "search[order]": "count",
                "limit": limit,
            }
        elif provider == "yande.re":
            endpoint = "https://yande.re/tag.json"
            params = {"name": f"{prefix}*", "limit": limit}
        elif provider == "Gelbooru":
            endpoint = "https://gelbooru.com/index.php"
            params = {
                "page": "dapi",
                "s": "tag",
                "q": "index",
                "json": 1,
                "name_pattern": f"{prefix}%",
                "limit": limit,
                "user_id": self.user_id,
                "api_key": self.api_key,
            }
        else:
            endpoint = "https://api.rule34.xxx/index.php"
            params = {
                "page": "dapi",
                "s": "tag",
                "q": "index",
                "json": 1,
                "name_pattern": f"{prefix}%",
                "limit": limit,
                "user_id": self.rule34_user_id,
                "api_key": self.rule34_api_key,
            }

        if provider == "yande.re":
            payloads = []
            errors = []
            for category in ("3", "4"):
                try:
                    payloads.append(
                        self._request_provider_json(
                            provider,
                            endpoint,
                            {**params, "type": category},
                            headers,
                        )
                    )
                except (
                    ProviderError,
                    requests.RequestException,
                    ValueError,
                ) as error:
                    errors.append(error)
                    _LOGGER.debug(
                        "Tag suggestions failed for %s category %s: %s",
                        provider,
                        category,
                        error,
                    )
            if not payloads and errors:
                raise ProviderError("Could not load tag suggestions from yande.re.")
        else:
            payloads = [
                self._request_provider_json(provider, endpoint, params, headers)
            ]
        tags = []
        for payload in payloads:
            if isinstance(payload, dict):
                entries = payload.get("tags", payload.get("tag", []))
                if isinstance(entries, dict):
                    entries = [entries]
            elif isinstance(payload, list):
                entries = payload
            else:
                raise ProviderError(f"{provider} returned an unexpected tag response.")

            for entry in entries:
                if not isinstance(entry, dict):
                    continue
                name = str(entry.get("name", "")).strip().casefold()
                raw_category = entry.get("category", entry.get("type"))
                if raw_category is None:
                    continue
                try:
                    category = int(raw_category)
                except (TypeError, ValueError):
                    continue
                if category not in {3, 4} or not name.startswith(prefix):
                    continue
                try:
                    count = max(
                        0, int(entry.get("post_count", entry.get("count", 0)))
                    )
                except (TypeError, ValueError):
                    count = 0
                tags.append((name, count))
        return tags

    def _search_all(self, query: str, rating: str, providers: list[str], page: int, page_size: int) -> SearchPage:
        results: dict[str, tuple[list[ImagePost], bool]] = {}
        errors: list[str] = []
        executor = ThreadPoolExecutor(max_workers=len(providers))
        jobs = {
            executor.submit(self._search_provider, name, query, rating, page, page_size): name
            for name in providers
        }
        try:
            for job in as_completed(jobs):
                name = jobs[job]
                try:
                    result = job.result()
                except ProviderError as error:
                    errors.append(f"{name}: {error}")
                    continue
                results[name] = result
        finally:
            executor.shutdown(wait=True)

        if not results and errors:
            raise ProviderError(" | ".join(errors))

        merged: list[ImagePost] = []
        seen: set[str] = set()
        max_provider_results = max(
            (len(posts) for posts, _has_more in results.values()),
            default=0,
        )
        for index in range(max_provider_results):
            for name in providers:
                posts = results.get(name, ([], False))[0]
                if index >= len(posts):
                    continue
                post = posts[index]
                key = post.checksum or post.image_url
                if key in seen:
                    continue
                seen.add(key)
                merged.append(post)
                if len(merged) >= page_size:
                    break
            if len(merged) >= page_size:
                break

        return SearchPage(
            tuple(merged),
            any(has_more for _posts, has_more in results.values()),
            tuple(errors),
        )

    def random_image(self, rating: str, provider: str, query: str = "", report_progress=None) -> tuple[ImagePost, bytes]:
        post = self.random_post(rating, provider, query)
        if post.media_type == "video":
            return post, b""
        try:
            return post, self.fetch_post_preview(post, report_progress)
        except ProviderError:
            raise
        except requests.RequestException as error:
            raise ProviderError(self._request_error_message(error)) from error

    def random_post(
        self,
        rating: str,
        provider: str,
        query: str = "",
        excluded_providers: frozenset[str] = frozenset(),
    ) -> ImagePost:
        if provider == "Gelbooru" and not (self.user_id and self.api_key):
            raise ProviderError("Gelbooru needs your user ID and API key. Add them in Settings.")
        if provider == "Rule34.xxx" and not (self.rule34_user_id and self.rule34_api_key):
            raise ProviderError("Rule34.xxx needs your user ID and API key. Add them in Settings.")

        available = [] if self.media_filter == "video" else ["yande.re"]
        if self.user_id and self.api_key:
            available.append("Gelbooru")
        if self.rule34_user_id and self.rule34_api_key:
            available.append("Rule34.xxx")
        available.append("Danbooru")
        failures: list[str] = []
        if provider == "All":
            available = [source for source in available if source not in excluded_providers]
            if not available:
                raise ProviderError("All providers failed: No untried providers remain.")
            executor = ThreadPoolExecutor(max_workers=len(available))
            jobs = {
                executor.submit(self._random_post_from_provider, rating, source, query): source
                for source in available
            }
            try:
                for job in as_completed(jobs):
                    source = jobs[job]
                    try:
                        post = job.result()
                    except ProviderError as error:
                        failures.append(f"{source}: {error}")
                    else:
                        self._remember_random_post(post, rating, query)
                        return post
            finally:
                for job in jobs:
                    if not job.done():
                        job.cancel()
                executor.shutdown(wait=False, cancel_futures=True)
            raise ProviderError("All providers failed: " + " | ".join(failures))

        post = self._random_post_from_provider(rating, provider, query)
        self._remember_random_post(post, rating, query)
        return post

    def _random_post_from_provider(self, rating: str, source: str, query: str) -> ImagePost:
        history_key = (source, rating, query.strip().casefold(), self.media_filter)
        with _RANDOM_HISTORY_LOCK:
            history = _RANDOM_HISTORY.setdefault(history_key, deque(maxlen=160))
            recent = set(history)

        # A random page can contain only one matching video. Try several
        # independently sampled pages before considering a recently shown post again.
        posts: list[ImagePost] = []
        candidates: list[ImagePost] = []
        pages_seen: set[int] = set()
        page_one_tried = False
        for _ in range(3):
            if source in {"yande.re", "Gelbooru", "Rule34.xxx"}:
                sample_page = random.randint(1, 120)
                while sample_page in pages_seen and len(pages_seen) < 120:
                    sample_page = random.randint(1, 120)
                pages_seen.add(sample_page)
            else:
                sample_page = 1

            sampled, _ = self._search_provider(source, query, rating, sample_page, 100, random_order=True)
            if not sampled and sample_page != 1 and not page_one_tried:
                page_one_tried = True
                sampled, _ = self._search_provider(source, query, rating, 1, 100, random_order=True)
            posts.extend(sampled)
            unique_posts = list({post.post_id: post for post in posts}.values())
            candidates = [post for post in unique_posts if post.post_id not in recent]
            if candidates:
                break

        if not posts:
            media_name = {"image": "image", "video": "video", "png": "PNG image", "all": "media"}[self.media_filter]
            raise ProviderError(f"No matching {media_name} was returned.")

        if not candidates:
            with _RANDOM_HISTORY_LOCK:
                last_post_id = history[-1] if history else None
            candidates = [post for post in unique_posts if post.post_id != last_post_id] or unique_posts

        return random.choice(candidates)

    def _remember_random_post(self, post: ImagePost, rating: str, query: str) -> None:
        history_key = (post.provider, rating, query.strip().casefold(), self.media_filter)
        with _RANDOM_HISTORY_LOCK:
            _RANDOM_HISTORY.setdefault(history_key, deque(maxlen=160)).append(post.post_id)

    def fetch_image(
        self,
        url: str,
        report_progress=None,
        *,
        timeout: tuple[float, float] = (5, 40),
        retry: bool = True,
    ) -> bytes:
        host = (urlparse(url).hostname or "").casefold()
        if not retry:
            self._raise_if_preview_host_failed(host)
        try:
            with self._session(retry=retry).get(
                url, headers=self._image_headers(url), timeout=timeout, stream=True
            ) as response:
                if not retry:
                    self._clear_preview_host_failure(host)
                if not response.ok:
                    raise ProviderError(f"Image server returned HTTP {response.status_code}.")
                kind = response.headers.get("Content-Type", "").lower()
                if kind and not (kind.startswith("image/") or "octet-stream" in kind):
                    raise ProviderError("The provider returned a response that is not an image.")
                total = int(response.headers.get("Content-Length", "0") or 0)
                received = 0
                chunks = []
                if report_progress:
                    report_progress(0 if total else -1)
                for block in response.iter_content(chunk_size=128 * 1024):
                    if not block:
                        continue
                    chunks.append(block)
                    received += len(block)
                    if report_progress:
                        report_progress(min(99, int(received * 100 / total)) if total else -1)
                if report_progress:
                    report_progress(100)
                return b"".join(chunks)
        except requests.RequestException as error:
            message = self._request_error_message(error)
            if not retry:
                self._record_preview_host_failure(host, message)
            raise ProviderError(message) from error

    @staticmethod
    def _raise_if_preview_host_failed(host: str) -> None:
        if not host:
            return
        message = ""
        with _PREVIEW_HOST_FAILURES_LOCK:
            failure = _PREVIEW_HOST_FAILURES.get(host)
            if failure:
                expires_at, message = failure
                if expires_at <= time.monotonic():
                    _PREVIEW_HOST_FAILURES.pop(host, None)
                    message = ""
        if message:
            raise ProviderError(f"{message} Skipping this host after a recent failure.")

    @staticmethod
    def _record_preview_host_failure(host: str, message: str) -> None:
        if host:
            with _PREVIEW_HOST_FAILURES_LOCK:
                _PREVIEW_HOST_FAILURES[host] = (
                    time.monotonic() + _PREVIEW_HOST_FAILURE_TTL,
                    message,
                )

    @staticmethod
    def _clear_preview_host_failure(host: str) -> None:
        if host:
            with _PREVIEW_HOST_FAILURES_LOCK:
                _PREVIEW_HOST_FAILURES.pop(host, None)

    def fetch_post_preview(self, post: ImagePost, report_progress=None) -> bytes:
        """Fetch the provider's lightweight sample for on-screen display.

        The original URL remains on ImagePost and is used by downloads and the
        explicit full-resolution action.
        """
        if post.media_type == "video":
            candidates = [url for url in reversed(post.preview_urls) if url != post.image_url]
        else:
            sample_url = post.sample_url or next(
                (url for url in post.preview_urls[1:] if url != post.image_url),
                "",
            )
            candidates = [sample_url] if sample_url and sample_url != post.image_url else []
            candidates.extend(
                url for url in post.preview_urls if url != post.image_url and url != sample_url
            )
        if not candidates:
            candidates.append(post.image_url)
        failures = []
        for url in dict.fromkeys(candidates):
            try:
                return self.fetch_image(url, report_progress, timeout=(3, 8), retry=False)
            except ProviderError as error:
                failures.append(str(error))
        raise ProviderError(failures[-1] if failures else "No image preview URL was supplied.")

    def save_image(
        self,
        post: ImagePost,
        destination: Path,
        report_progress,
        is_cancelled=None,
    ) -> Path:
        destination.parent.mkdir(parents=True, exist_ok=True)
        temporary = destination.with_name(destination.name + ".part")
        try:
            if is_cancelled and is_cancelled():
                raise DownloadCancelled()
            with self._session().get(post.image_url, headers=self._image_headers(post.image_url),
                                     timeout=(8, 40), stream=True) as response:
                if not response.ok:
                    raise ProviderError(f"Media server returned HTTP {response.status_code}.")
                total = int(response.headers.get("Content-Length", "0") or 0)
                received = 0
                with temporary.open("wb") as output:
                    for block in response.iter_content(chunk_size=128 * 1024):
                        if is_cancelled and is_cancelled():
                            raise DownloadCancelled()
                        if block:
                            output.write(block)
                            received += len(block)
                            report_progress(min(99, int(received * 100 / total)) if total else -1)
                if is_cancelled and is_cancelled():
                    raise DownloadCancelled()
                temporary.replace(destination)
        except Exception:
            temporary.unlink(missing_ok=True)
            raise
        report_progress(100)
        return destination

    def create_video_stream(
        self, post: ImagePost, max_height: int | None = None
    ) -> VideoStreamProxy:
        """Stream the best available provider rendition under the requested height."""
        if post.media_type != "video":
            raise ProviderError("The selected post is not a video.")
        source_url = post.image_url
        if max_height:
            matching = [
                (url, width, height)
                for url, width, height in post.video_variants
                if height and height <= max_height
            ]
            if matching:
                source_url = max(matching, key=lambda item: item[2])[0]
        return VideoStreamProxy(self, post, source_url)

    def _search_provider(self, provider: str, query: str, rating: str, page: int, limit: int, random_order: bool = False):
        rating_tags = {
            "sfw": ("s",),
            "nsfw": NSFW_RATING_TAGS[self.nsfw_rating],
            "all": (None,),
        }.get(rating)
        if rating_tags is None:
            raise ProviderError(f"Unknown rating filter: {rating}")
        if provider not in PROVIDERS:
            raise ProviderError(f"Unknown provider: {provider}")

        # yande.re is an image-only board. For the booru APIs, request the
        # video's tag from the server so video posts are not hidden behind a
        # page of image posts and then discarded by the client-side filter.
        if self.media_filter == "video" and provider == "yande.re":
            return [], False

        queries = [self._booru_search_tags(query, prefix_match=True)]
        prefix_fallback = self._booru_prefix_fallback(query)
        if prefix_fallback and prefix_fallback not in queries:
            queries.append(prefix_fallback)

        failures: list[str] = []
        for tags in queries:
            posts: list[ImagePost] = []
            has_more = False
            for rating_tag in rating_tags:
                request_tags = list(tags)
                if self.media_filter == "video" and provider != "yande.re":
                    request_tags.append("video")
                if self.media_filter == "png":
                    if provider == "yande.re":
                        if "transparent_png" not in {
                            tag.casefold() for tag in request_tags
                        }:
                            request_tags.append("transparent_png")
                    elif provider == "Danbooru":
                        request_tags.append("filetype:png")
                if rating_tag:
                    rating_names = {
                        "Gelbooru": {"s": "general", "q": "questionable", "e": "explicit"},
                        # Rule34 documents the full rating tags (rating:safe,
                        # rating:questionable, rating:explicit); shorthand such
                        # as rating:e can be treated as an ordinary tag and yield
                        # an empty result set.
                        "Rule34.xxx": {"s": "safe", "q": "questionable", "e": "explicit"},
                    }
                    provider_rating = rating_names.get(provider, {}).get(rating_tag, rating_tag)
                    request_tags.append(f"rating:{provider_rating}")

                request_limit = (
                    100
                    if self.media_filter == "png" and provider in {"Gelbooru", "Rule34.xxx"}
                    else min(limit + 1, 100)
                )
                params = {"tags": " ".join(request_tags), "limit": request_limit, "page": page}
                headers = {"Accept": "application/json"}
                if provider == "Danbooru":
                    endpoint = "https://danbooru.donmai.us/posts.json"
                    headers["Accept-Version"] = "v7"
                    if random_order:
                        params["random"] = 1
                elif provider == "yande.re":
                    endpoint = "https://yande.re/post.json"
                    params["api_version"] = 2
                elif provider == "Gelbooru":
                    endpoint = "https://gelbooru.com/index.php"
                    params.pop("page", None)
                    params.update({"page": "dapi", "s": "post", "q": "index", "pid": max(0, page - 1), "json": 1})
                    params.update({"user_id": self.user_id, "api_key": self.api_key})
                else:
                    endpoint = "https://api.rule34.xxx/index.php"
                    params.pop("page", None)
                    params.update({"page": "dapi", "s": "post", "q": "index", "pid": max(0, page - 1), "json": 1})
                    params.update({"user_id": self.rule34_user_id, "api_key": self.rule34_api_key})

                try:
                    payload = self._request_provider_json(provider, endpoint, params, headers)
                except ProviderError as error:
                    failures.append(str(error))
                    break
                except requests.Timeout as error:
                    failures.append("The provider request timed out. Check the connection or retry shortly.")
                    break
                except requests.exceptions.SSLError as error:
                    failures.append("TLS certificate verification failed while connecting to the provider.")
                    break
                except requests.ConnectionError as error:
                    if self.use_doh:
                        failures.append("Could not connect using the selected DoH resolver. Check its endpoint or turn DoH off in Settings.")
                    else:
                        failures.append("Could not connect to the provider. Check DNS, firewall, or network access.")
                    break
                except requests.RequestException as error:
                    failures.append(self._request_error_message(error))
                    break
                except ValueError:
                    failures.append("The provider returned an unreadable response.")
                    break

                raw_posts = self._post_list(payload)
                has_more = has_more or len(raw_posts) > limit
                for raw in raw_posts[:limit]:
                    post = self._normalize(raw, provider)
                    if not post or not self._rating_matches(
                        post.rating, rating, self.nsfw_rating
                    ):
                        continue
                    if not self._parent_policy_matches(post):
                        continue
                    if self.media_filter == "png":
                        if Path(urlparse(post.image_url).path).suffix.casefold() != ".png":
                            continue
                    elif self.media_filter != "all" and post.media_type != self.media_filter:
                        continue
                    if rating == "sfw" and post.tags.intersection(SFW_BLOCK_TAGS):
                        continue
                    if self.custom_block_tags.intersection(post.tags):
                        continue
                    if self.filter_gore and post.tags.intersection(GORE_BLOCK_TAGS):
                        continue
                    if self.filter_ai_generated and post.tags.intersection(AI_GENERATED_BLOCK_TAGS):
                        continue
                    # Some sources, especially yande.re, do not tag posts with
                    # 1girl/female_focus. Exclude explicit male tags, but don't
                    # discard otherwise valid posts just because gender is untagged.
                    if self.exclude_male and post.tags.intersection(MALE_TAGS):
                        continue
                    posts.append(post)

            if posts:
                return posts[:limit], has_more
        if failures:
            raise ProviderError(failures[-1])
        return [], False

    def _request_provider_json(self, provider: str, endpoint: str, params: dict, headers: dict):
        uses_api_credentials = (
            provider == "Gelbooru" and bool(self.user_id and self.api_key)
        ) or (
            provider == "Rule34.xxx" and bool(self.rule34_user_id and self.rule34_api_key)
        )
        timeout = (4, 10)
        attempts = 1
        for attempt in range(attempts):
            try:
                response = self._session(retry=False).get(
                    endpoint, params=params, headers=headers, timeout=timeout
                )
                if not response.ok:
                    if uses_api_credentials and response.status_code in {401, 403}:
                        message = f"{provider} rejected API access. Check its user ID and API key in Settings."
                    else:
                        messages = {
                            403: "HTTP 403: access was denied by the provider or its network protection.",
                            429: "HTTP 429: the provider is rate limiting requests. Wait a moment and retry.",
                            500: "HTTP 500: the provider is having a server error.",
                            502: "HTTP 502: the provider gateway is temporarily unavailable.",
                            503: "HTTP 503: the provider is temporarily unavailable or under maintenance.",
                            504: "HTTP 504: the provider gateway timed out.",
                        }
                        message = messages.get(response.status_code, f"HTTP {response.status_code}: the provider rejected the request.")
                    raise ProviderError(message)
                try:
                    payload = response.json()
                except ValueError as error:
                    body_text = response.text.strip()
                    body = body_text.casefold()
                    if provider == "Gelbooru":
                        if any(
                            message in body
                            for message in ("missing authentication", "invalid api key", "invalid user_id")
                        ):
                            raise ProviderError(
                                "Gelbooru rejected API authentication. Check your user ID and API key in Settings."
                            ) from error
                        try:
                            root = ET.fromstring(body_text)
                            root_name = root.tag.casefold()
                            if root_name in {"posts", "tags"}:
                                xml_status = " ".join(root.attrib.values()).casefold()
                                if (
                                    root.attrib.get("success", "").casefold() in {"false", "0"}
                                    or "search down" in xml_status
                                ):
                                    raise ProviderError(
                                        "Gelbooru search is temporarily unavailable. Retry in a little while."
                                    )
                                entry_name = "post" if root_name == "posts" else "tag"
                                payload = [
                                    dict(entry.attrib) for entry in root.findall(entry_name)
                                ]
                            elif root.tag.casefold() == "error":
                                raise ProviderError(
                                    "Gelbooru returned a DAPI error. Check API access and retry."
                                )
                            elif root.tag.casefold() == "html":
                                raise ProviderError(
                                    "Gelbooru returned an HTML page instead of JSON or DAPI XML. "
                                    "Check the credentials or retry later."
                                )
                            else:
                                raise ProviderError("Gelbooru returned unexpected DAPI data.")
                        except ET.ParseError:
                            raise ProviderError(
                                "Gelbooru returned neither JSON nor DAPI XML. Check the credentials "
                                "or retry later if the provider is having an issue."
                            ) from error
                    elif provider == "Rule34.xxx":
                        if any(message in body for message in ("missing authentication", "invalid api key", "invalid user_id")):
                            raise ProviderError("Rule34.xxx rejected API authentication. Check your user ID and API key in Settings.") from error
                        # Rule34's DAPI can return the legacy XML document even
                        # when json=1 is requested. Normalize its <post ... />
                        # elements to the same list shape as the JSON endpoint.
                        try:
                            root = ET.fromstring(body_text)
                            root_name = root.tag.casefold()
                            if root_name in {"posts", "tags"}:
                                xml_status = " ".join(root.attrib.values()).casefold()
                                if root.attrib.get("success", "").casefold() in {"false", "0"} or "search down" in xml_status:
                                    raise ProviderError("Rule34.xxx search is temporarily unavailable. Retry in a little while.")
                                entry_name = "post" if root_name == "posts" else "tag"
                                payload = [
                                    dict(entry.attrib) for entry in root.findall(entry_name)
                                ]
                            else:
                                raise ValueError("Unexpected XML root")
                        except ET.ParseError:
                            raise ProviderError(
                                "Rule34.xxx returned neither JSON nor DAPI XML. Check the API credentials, "
                                "or retry later if the provider is having an issue."
                            ) from error
                    else:
                        raise
                if provider == "Rule34.xxx" and isinstance(payload, dict):
                    detail = " ".join(str(payload.get(key, "")) for key in ("success", "message", "error", "reason")).casefold()
                    if "missing authentication" in detail or "invalid api key" in detail:
                        raise ProviderError("Rule34.xxx rejected API authentication. Check your user ID and API key in Settings.")
                    if str(payload.get("success", "")).casefold() in {"false", "0"} or "search down" in detail:
                        raise ProviderError("Rule34.xxx search is temporarily unavailable. Retry in a little while.")
                return payload
            except requests.Timeout as error:
                if attempt + 1 < attempts:
                    time.sleep(0.8)
                    continue
                if uses_api_credentials:
                    raise ProviderError(
                        f"{provider} request timed out. Its API may be overloaded; retry later."
                    ) from error
                raise

    def check_provider_connection(self, provider: str) -> str:
        headers = {"Accept": "application/json"}
        params = {"tags": "", "limit": 1, "page": 1}
        if provider == "Danbooru":
            endpoint = "https://danbooru.donmai.us/posts.json"
            headers["Accept-Version"] = "v7"
        elif provider == "yande.re":
            endpoint = "https://yande.re/post.json"
            params["api_version"] = 2
        elif provider == "Gelbooru":
            endpoint = "https://gelbooru.com/index.php"
            params.update({
                "page": "dapi",
                "s": "post",
                "q": "index",
                "pid": 0,
                "json": 1,
                "user_id": self.user_id,
                "api_key": self.api_key,
            })
        elif provider == "Rule34.xxx":
            endpoint = "https://api.rule34.xxx/index.php"
            params.update({
                "page": "dapi",
                "s": "post",
                "q": "index",
                "pid": 0,
                "json": 1,
                "user_id": self.rule34_user_id,
                "api_key": self.rule34_api_key,
            })
        else:
            return "PROVIDER_ERROR - Unknown provider."

        try:
            response = self._session(retry=False).get(
                endpoint,
                params=params,
                headers=headers,
                timeout=(4, 10),
            )
        except requests.Timeout:
            return "TIMEOUT (RTO) - Request timed out before an HTTP response."
        except requests.exceptions.SSLError:
            return "TLS_ERROR - TLS certificate verification failed."
        except requests.ConnectionError as error:
            return f"CONNECTION_ERROR - {self._request_error_message(error)}"
        except requests.RequestException as error:
            return f"REQUEST_ERROR - {self._request_error_message(error)}"

        status_messages = {
            200: "Connection healthy",
            401: "API authentication required or rejected",
            403: "Access denied by the provider or network protection",
            404: "API endpoint not found",
            408: "Provider request timed out",
            429: "Rate limited; retry later",
            500: "Provider server error",
            502: "Provider gateway unavailable",
            503: "Provider temporarily unavailable",
            504: "Provider gateway timed out",
        }
        message = status_messages.get(
            response.status_code,
            "Connection healthy" if 200 <= response.status_code < 300
            else response.reason or "Unexpected HTTP response",
        )
        return f"HTTP {response.status_code} - {message}"

    def _request_error_message(self, error: requests.RequestException) -> str:
        cause = getattr(error, "__cause__", None)
        if cause is None and getattr(error, "args", None):
            cause = getattr(error.args[0], "reason", None)
        detail = str(cause or error)
        lowered = detail.casefold()
        if "name resolution" in lowered or "getaddrinfo failed" in lowered or "name or service not known" in lowered:
            prefix = "DNS lookup failed"
            if self.use_doh:
                prefix = "DNS lookup failed, including the configured DoH resolver"
        elif "certificate verify failed" in lowered or "ssl" in lowered:
            prefix = "TLS certificate validation failed"
        elif "timed out" in lowered or "timeout" in lowered:
            prefix = "The provider request timed out"
        elif "connection" in lowered or "network is unreachable" in lowered:
            prefix = "Could not establish a network connection"
        else:
            prefix = f"Provider request failed ({type(error).__name__})"
        # Avoid showing request URLs because authenticated provider queries contain
        # account credentials. Keep the underlying exception class for diagnosis.
        reason_type = type(cause).__name__ if cause is not None else type(error).__name__
        return f"{prefix} ({reason_type}). Check the provider/network and retry."

    def _session(self, *, retry: bool = True) -> requests.Session:
        session_name = "client" if retry else "search_client"
        client = getattr(self._sessions, session_name, None)
        if client is None:
            client = requests.Session()
            retry_policy = (
                Retry(total=2, connect=2, read=1, status=0, backoff_factor=0.3,
                      allowed_methods=frozenset({"GET"}),
                      respect_retry_after_header=True)
                if retry else Retry(total=0)
            )
            client.mount("https://", HTTPAdapter(max_retries=retry_policy))
            client.headers.update({"User-Agent": "Waifu Gallery/0.1 (Windows desktop image browser)"})
            setattr(self._sessions, session_name, client)
        return client

    @staticmethod
    def _booru_search_tags(query: str, prefix_match: bool = False) -> list[str]:
        tags: list[str] = []
        for chunk in query.split(","):
            value = chunk.strip()
            if not value:
                continue
            if " " in value and "_" not in value:
                value = value.replace(" ", "_")
            chunk_tags = value.split()
            if prefix_match and len(chunk_tags) == 1:
                tag = chunk_tags[0]
                if tag and not any(mark in tag for mark in "*~()") and ":" not in tag and not tag.startswith("-"):
                    chunk_tags[0] = f"{tag}*"
            tags.extend(chunk_tags)
        return tags

    @staticmethod
    def _booru_prefix_fallback(query: str) -> list[str] | None:
        value = query.strip()
        if not value or "_" in value or any(mark in value for mark in "*~():"):
            return None
        first_chunk = value.split(",", 1)[0].strip().split()
        if len(first_chunk) != 1:
            return None
        first = first_chunk[0].casefold()
        if len(first) < 3:
            return None
        return [f"{first}*"]

    @staticmethod
    def _post_list(payload) -> list[dict]:
        if isinstance(payload, dict):
            payload = payload.get("posts", payload.get("post", []))
        if isinstance(payload, dict):
            payload = [payload]
        return [post for post in payload if isinstance(post, dict)] if isinstance(payload, list) else []

    @classmethod
    def _normalize(cls, raw: dict, provider: str) -> ImagePost | None:
        # file_url is the original media. sample/jpeg URLs often point to a
        # still-image preview even when the post itself is a video.
        file_ext = str(raw.get("file_ext") or "").strip().casefold().lstrip(".")
        is_declared_video = f".{file_ext}" in VIDEO_EXTENSIONS
        media_urls = [
            cls._absolute(cls._first(raw, field))
            for field in ("file_url", "large_file_url", "jpeg_url", "sample_url")
        ]
        image_url = next(
            (url for url in media_urls
             if url and Path(urlparse(url).path).suffix.casefold() in VIDEO_EXTENSIONS),
            "",
        ) if is_declared_video else ""
        if not image_url:
            image_url = cls._first(raw, "file_url")
        if not image_url and raw.get("directory") and raw.get("image"):
            image_name = str(raw["image"])
            if provider == "Gelbooru":
                image_url = f"https://img3.gelbooru.com/images/{raw['directory']}/{image_name}"
            elif provider == "Rule34.xxx":
                image_url = f"https://img.rule34.xxx/images/{raw['directory']}/{image_name}"
        if not image_url:
            image_url = cls._first(raw, "large_file_url", "jpeg_url", "sample_url")
        image_url = cls._absolute(image_url)
        if not image_url.startswith(("https://", "http://")):
            return None
        suffix = Path(urlparse(image_url).path).suffix.casefold()
        is_video = suffix in VIDEO_EXTENSIONS or f".{file_ext}" in VIDEO_EXTENSIONS
        media_type = "video" if is_video else "image"
        preview_file_url = cls._absolute(cls._first(raw, "preview_file_url", "preview_url"))
        sample_url = cls._absolute(cls._first(raw, "sample_url", "jpeg_url"))
        large_file_url = cls._absolute(cls._first(raw, "large_file_url"))
        preview_candidates = (
            (sample_url, preview_file_url, image_url)
            if is_video
            else (preview_file_url, sample_url, large_file_url, image_url)
        )
        previews = tuple(dict.fromkeys(
            url for url in preview_candidates
            if url and Path(urlparse(url).path).suffix.casefold() not in VIDEO_EXTENSIONS
        ))
        tag_data = [raw.get(key) for key in ("tags", "tag_string", "tag_string_general", "tag_string_character", "tag_string_copyright", "tag_string_artist")]
        tags = frozenset(tag for value in tag_data for tag in cls._tags(value))
        character_tags = cls._categorized_tags(
            raw,
            ("tag_string_character",),
            {"4", "character"},
        )
        series_tags = cls._categorized_tags(
            raw,
            ("tag_string_copyright", "tag_string_series"),
            {"3", "copyright", "series"},
        )
        rating = str(raw.get("rating", "")).lower()
        rating = {"general": "s", "safe": "s", "sensitive": "q", "questionable": "q", "explicit": "e"}.get(rating, rating)
        commentary = raw.get("artist_commentary")
        commentary_title = ""
        if isinstance(commentary, dict):
            commentary_title = cls._first(commentary, "original_title", "translated_title", "title")
        title = cls._first(
            raw, "title", "post_title", "caption", "artist_commentary_title",
            "translated_commentary_title",
        ) or commentary_title
        artists = tuple(str(raw.get("tag_string_artist", "")).split())
        remote_id = str(raw.get("id") or raw.get("md5") or image_url)
        post_id = f"{provider.casefold()}-{remote_id}"
        try:
            width = max(0, int(raw.get("width") or 0))
            height = max(0, int(raw.get("height") or 0))
        except (TypeError, ValueError):
            width = height = 0
        video_variants = []
        variant_dimensions = {
            "file_url": (width, height),
            "large_file_url": (
                cls._safe_int(raw.get("large_width") or width),
                cls._safe_int(raw.get("large_height") or height),
            ),
            "sample_url": (
                cls._safe_int(raw.get("sample_width")),
                cls._safe_int(raw.get("sample_height")),
            ),
            "jpeg_url": (
                cls._safe_int(raw.get("jpeg_width")),
                cls._safe_int(raw.get("jpeg_height")),
            ),
        }
        for field, (variant_width, variant_height) in variant_dimensions.items():
            variant_url = cls._absolute(cls._first(raw, field))
            if (
                variant_url.startswith(("https://", "http://"))
                and Path(urlparse(variant_url).path).suffix.casefold() in VIDEO_EXTENSIONS
            ):
                video_variants.append((variant_url, variant_width, variant_height))
        if not any(url == image_url for url, _width, _height in video_variants):
            video_variants.insert(0, (image_url, width, height))
        video_variants = list(dict.fromkeys(video_variants))
        return ImagePost(post_id, provider, image_url, previews,
                         rating, tags, artists, str(raw.get("source") or ""), str(raw.get("md5") or ""),
                         title, media_type, width, height, tuple(video_variants), sample_url,
                         character_tags, series_tags)

    @staticmethod
    def _first(data: dict, *fields: str) -> str:
        for field in fields:
            value = data.get(field)
            if isinstance(value, str) and value and value != "null":
                return value
        return ""

    @staticmethod
    def _safe_int(value) -> int:
        try:
            return max(0, int(value or 0))
        except (TypeError, ValueError):
            return 0

    @staticmethod
    def _absolute(url: str) -> str:
        return f"https:{url}" if url.startswith("//") else url

    @staticmethod
    def _tags(value) -> set[str]:
        if isinstance(value, str):
            return {part.lower() for part in value.split()}
        if isinstance(value, list):
            return {str(item.get("name") if isinstance(item, dict) else item).lower() for item in value if item}
        if isinstance(value, dict):
            if isinstance(value.get("name"), str):
                return {value["name"].lower()}
            return {str(name).lower() for name in value}
        return set()

    @classmethod
    def _categorized_tags(
        cls,
        raw: dict,
        fields: tuple[str, ...],
        categories: set[str],
    ) -> tuple[str, ...]:
        tags = {tag for field in fields for tag in cls._tags(raw.get(field))}
        raw_tags = raw.get("tags")
        if isinstance(raw_tags, list):
            entries = raw_tags
        elif isinstance(raw_tags, dict):
            if isinstance(raw_tags.get("name"), str):
                entries = [raw_tags]
            else:
                entries = [
                    {
                        "name": name,
                        "category": (
                            value.get("category", value.get("type"))
                            if isinstance(value, dict)
                            else value
                        ),
                    }
                    for name, value in raw_tags.items()
                ]
        else:
            entries = []
        for entry in entries:
            if not isinstance(entry, dict):
                continue
            category = str(
                entry.get("category") or entry.get("type") or ""
            ).casefold()
            name = entry.get("name")
            if category in categories and isinstance(name, str) and name:
                tags.add(name.casefold())
        return tuple(sorted(tags))

    @staticmethod
    def _rating_matches(value: str, choice: str, nsfw_rating: str = "q_e") -> bool:
        return (
            choice == "all"
            or (choice == "sfw" and value == "s")
            or (
                choice == "nsfw"
                and value in NSFW_RATING_TAGS.get(nsfw_rating, NSFW_RATING_TAGS["q_e"])
            )
        )

    def _parent_policy_matches(self, post: ImagePost) -> bool:
        rating_rank = {"s": 0, "q": 1, "e": 2}
        if self.parent_max_rating is not None:
            post_rank = rating_rank.get(post.rating)
            maximum_rank = rating_rank[self.parent_max_rating]
            if post_rank is None or post_rank > maximum_rank:
                return False
        return not self.parent_allowed_tags or bool(post.tags.intersection(self.parent_allowed_tags))

    @staticmethod
    def _image_headers(url: str) -> dict[str, str]:
        host = (urlparse(url).hostname or "").lower()
        headers = {"Accept": "image/avif,image/webp,image/*,*/*;q=0.8"}
        if host == "gelbooru.com" or host.endswith(".gelbooru.com"):
            headers["Referer"] = "https://gelbooru.com/"
        elif host == "rule34.xxx" or host.endswith(".rule34.xxx"):
            headers["Referer"] = "https://rule34.xxx/"
        return headers
