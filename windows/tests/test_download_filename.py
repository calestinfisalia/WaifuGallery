import os
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import Mock

os.environ.setdefault("QT_QPA_PLATFORM", "offscreen")

from PySide6.QtCore import QSize
from PySide6.QtWidgets import QApplication

from waifu_gallery.data_backup import create_payload, normalize_payload
from waifu_gallery.models import ImagePost
from waifu_gallery.providers import BooruCatalog
from waifu_gallery.ui.main_window import MainWindow


class DownloadFilenameTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.app = QApplication.instance() or QApplication([])

    def test_filename_uses_searchable_character_series_and_stable_post_code(self):
        post = ImagePost(
            post_id="danbooru-123",
            provider="Danbooru",
            image_url="https://example.com/image.jpg?size=original",
            preview_urls=(),
            rating="s",
            tags=frozenset({
                "1girl",
                "alternate_breast_size_(larger)",
                "hsin_(wuthering_waves)",
            }),
        )
        owner = Mock()
        owner.settings.get.return_value = "C:/Downloads"
        owner._download_name_slug = MainWindow._download_name_slug
        owner._compound_character_tag = MainWindow._compound_character_tag

        first_path = MainWindow._default_download_path(owner, post)
        same_post_path = MainWindow._default_download_path(
            owner,
            ImagePost(
                post_id=post.post_id,
                provider=post.provider,
                image_url=post.image_url,
                preview_urls=(),
                rating="s",
                tags=frozenset({"hsin_(wuthering_waves)"}),
            ),
        )

        self.assertRegex(
            first_path.name,
            r"^waifu-hsin-wuthering-waves-[0-9a-f]{10}\.jpg$",
        )
        self.assertEqual(first_path, same_post_path)

    def test_filename_prefers_series_compound_over_generic_parenthetical_tag(self):
        post = ImagePost(
            post_id="rule34.xxx-19134530",
            provider="Rule34.xxx",
            image_url="https://example.com/image.png",
            preview_urls=(),
            rating="q",
            tags=frozenset({
                "alternate_breast_size_(larger)",
                "seed_(zenless_zone_zero)",
            }),
        )
        owner = Mock()
        owner.settings.get.return_value = "C:/Downloads"
        owner._download_name_slug = MainWindow._download_name_slug
        owner._compound_character_tag = MainWindow._compound_character_tag

        path = MainWindow._default_download_path(owner, post)

        self.assertEqual(
            path.name,
            "waifu-seed-zenless-zone-zero-bdfaf15952.png",
        )

    def test_filename_does_not_guess_character_from_untyped_tags(self):
        post = ImagePost(
            post_id="yande-re-456",
            provider="yande.re",
            image_url="https://example.com/image.jpg",
            preview_urls=(),
            rating="s",
            tags=frozenset({
                "heels",
                "meisansan",
                "nipples",
                "no_bra",
                "nopan",
                "torn_clothes",
                "tsukatsuki_rio",
                "wet",
            }),
        )
        owner = Mock()
        owner.settings.get.return_value = "C:/Downloads"
        owner._download_name_slug = MainWindow._download_name_slug
        owner._compound_character_tag = MainWindow._compound_character_tag

        path = MainWindow._default_download_path(owner, post)

        self.assertRegex(
            path.name,
            r"^waifu-yande-re-[0-9a-f]{10}\.jpg$",
        )

    def test_compound_character_tag_precedes_unrelated_category_tags(self):
        post = ImagePost(
            post_id="rule34-789",
            provider="Rule34.xxx",
            image_url="https://example.com/image.jpg",
            preview_urls=(),
            rating="q",
            tags=frozenset({
                "business_suit",
                "kafka_(honkai:_star_rail)",
            }),
            character_tags=("honkai_(series)",),
            series_tags=("honkai_star_rail",),
        )
        owner = Mock()
        owner.settings.get.return_value = "C:/Downloads"
        owner._download_name_slug = MainWindow._download_name_slug
        owner._compound_character_tag = MainWindow._compound_character_tag

        path = MainWindow._default_download_path(owner, post)

        self.assertRegex(
            path.name,
            r"^waifu-kafka-honkai-star-rail-[0-9a-f]{10}\.jpg$",
        )

    def test_provider_normalization_keeps_character_and_series_categories(self):
        post = BooruCatalog._normalize(
            {
                "id": 123,
                "file_url": "https://example.com/image.jpg",
                "tag_string_character": "hsin_(wuthering_waves)",
                "tag_string_copyright": "wuthering_waves",
            },
            "Danbooru",
        )

        self.assertIsNotNone(post)
        self.assertEqual(post.character_tags, ("hsin_(wuthering_waves)",))
        self.assertEqual(post.series_tags, ("wuthering_waves",))

    def test_provider_normalization_reads_category_maps(self):
        post = BooruCatalog._normalize(
            {
                "id": 124,
                "file_url": "https://example.com/image.jpg",
                "tags": {
                    "yae_miko": {"type": 4},
                    "genshin_impact": {"category": 3},
                },
            },
            "yande.re",
        )

        self.assertIsNotNone(post)
        self.assertEqual(post.tags, frozenset({"yae_miko", "genshin_impact"}))
        self.assertEqual(post.character_tags, ("yae_miko",))
        self.assertEqual(post.series_tags, ("genshin_impact",))

    def test_gelbooru_flat_tags_are_resolved_before_building_filename(self):
        post = BooruCatalog._normalize(
            {
                "id": 123,
                "file_url": "https://example.com/image.jpg",
                "tags": (
                    "alternate_breast_size_(larger) yae_miko "
                    "genshin_impact thatdogbow stomach thighs"
                ),
            },
            "Gelbooru",
        )
        catalog = BooruCatalog(credentials=("12345", "test-key"))
        catalog._request_provider_json = Mock(return_value={
            "tag": [
                {"name": "yae_miko", "type": "4"},
                {"name": "genshin_impact", "type": "3"},
            ],
        })

        resolved_post = catalog.resolve_tag_categories((post,))[0]
        owner = Mock()
        owner.settings.get.return_value = "C:/Downloads"
        owner._download_name_slug = MainWindow._download_name_slug
        owner._compound_character_tag = MainWindow._compound_character_tag

        path = MainWindow._default_download_path(owner, resolved_post)

        self.assertEqual(resolved_post.character_tags, ("yae_miko",))
        self.assertEqual(resolved_post.series_tags, ("genshin_impact",))
        self.assertRegex(
            path.name,
            r"^waifu-yae-miko-genshin-impact-[0-9a-f]{10}\.jpg$",
        )
        request = catalog._request_provider_json.call_args
        self.assertEqual(request.args[0], "Gelbooru")
        self.assertEqual(
            request.args[2]["names"],
            "alternate_breast_size_(larger) genshin_impact stomach "
            "thatdogbow thighs yae_miko",
        )

    def test_rule34_flat_tags_use_its_authenticated_tag_api(self):
        post = BooruCatalog._normalize(
            {
                "id": 789,
                "file_url": "https://example.com/image.jpg",
                "tags": "kafka honkai_star_rail",
            },
            "Rule34.xxx",
        )
        catalog = BooruCatalog(rule34_credentials=("23456", "test-key"))
        catalog._request_provider_json = Mock(return_value={
            "tag": [
                {"name": "kafka", "type": 4},
                {"name": "honkai_star_rail", "type": 3},
            ],
        })

        resolved_post = catalog.resolve_tag_categories((post,))[0]

        self.assertEqual(resolved_post.character_tags, ("kafka",))
        self.assertEqual(resolved_post.series_tags, ("honkai_star_rail",))
        request = catalog._request_provider_json.call_args
        self.assertEqual(request.args[0], "Rule34.xxx")
        self.assertEqual(
            request.args[1],
            "https://api.rule34.xxx/index.php",
        )
        self.assertEqual(request.args[2]["user_id"], "23456")

    def test_yande_related_tags_resolve_character_and_series_dynamically(self):
        post = BooruCatalog._normalize(
            {
                "id": 456,
                "file_url": "https://example.com/image.png",
                "tags": (
                    "alternate_breast_size_(larger) yae_miko "
                    "genshin_impact animal_ears"
                ),
            },
            "yande.re",
        )
        catalog = BooruCatalog()

        def related_tags(_provider, _endpoint, params, _headers):
            if params["type"] == "character":
                return {
                    "yae_miko": [["yae_miko", 3084]],
                    "genshin_impact": [["yae_miko", 3083]],
                }
            return {
                "yae_miko": [["genshin_impact", 3083]],
                "genshin_impact": [["genshin_impact", 42743]],
            }

        catalog._request_provider_json = Mock(side_effect=related_tags)
        resolved_post = catalog.resolve_tag_categories((post,))[0]
        owner = Mock()
        owner.settings.get.return_value = "C:/Downloads"
        owner._download_name_slug = MainWindow._download_name_slug
        owner._compound_character_tag = MainWindow._compound_character_tag

        path = MainWindow._default_download_path(owner, resolved_post)

        self.assertEqual(resolved_post.character_tags, ("yae_miko",))
        self.assertEqual(resolved_post.series_tags, ("genshin_impact",))
        self.assertRegex(
            path.name,
            r"^waifu-yae-miko-genshin-impact-[0-9a-f]{10}\.png$",
        )
        self.assertEqual(catalog._request_provider_json.call_count, 2)

    def test_backup_keeps_character_and_series_tags_on_favorites(self):
        favorite = {
            "post_id": "danbooru-123",
            "provider": "Danbooru",
            "image_url": "https://example.com/image.jpg",
            "character_tags": ["hsin"],
            "series_tags": ["wuthering_waves"],
        }

        class Settings:
            use_doh = False

            def get(self, key, default=None):
                return {"favorites/posts": [favorite]}.get(key, default)

        payload = create_payload(Settings(), sections=("favorites",))

        self.assertEqual(payload["favorites"][0]["character_tags"], ["hsin"])
        self.assertEqual(payload["favorites"][0]["series_tags"], ["wuthering_waves"])
        self.assertEqual(
            normalize_payload(payload)["favorites"][0]["character_tags"],
            ["hsin"],
        )

    def test_icon_loads_native_windows_icon_sizes(self):
        icon = MainWindow._app_icon()

        self.assertFalse(icon.isNull())
        self.assertIn(QSize(16, 16), icon.availableSizes())
        self.assertIn(QSize(256, 256), icon.availableSizes())

    def test_legacy_named_file_is_detected_before_favorite_download(self):
        post = ImagePost(
            post_id="danbooru-123",
            provider="Danbooru",
            image_url="https://example.com/image.jpg",
            preview_urls=(),
            rating="s",
            tags=frozenset(),
        )
        owner = Mock()
        owner.downloads.has_saved_post.return_value = False
        owner._legacy_download_stems = MainWindow._legacy_download_stems

        with TemporaryDirectory() as folder:
            target = Path(folder) / "waifu-hsin-wuthering-waves-code.jpg"
            legacy = Path(folder) / "waifu_danbooru-123.jpg"
            legacy.write_bytes(b"old media")

            self.assertTrue(
                MainWindow._has_existing_favorite_download(owner, post, target)
            )
