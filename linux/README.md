# Waifu Gallery for Linux

This directory is a separate Linux port of the Windows Python/PySide6 application. Shared provider, video, filter, DoH, favorites, media-info, and backup features are kept aligned with the Windows application while Linux launch and packaging files remain separate.

## Status

Linux version 0.1.20 is published as x86_64 AppImage and Flatpak packages in [`linux-v0.1.20`](https://github.com/calestinfisalia/WaifuGallery/releases/tag/linux-v0.1.20). It carries aligned Favorites filters, deduplicating favorite import choices, and compact keyword/history settings pages. The update feed points to this release. The compatibility release `v0.1.16` remains the global Latest release for older clients. The Linux 0.1.15 package is intentionally skipped. Validate window-manager behavior under Wayland/X11 and multimedia codec availability on target desktop distributions.

The source uses PySide6, Qt Multimedia, requests, Qt SVG assets, and per-user `QSettings`. Network access is needed for image providers, optional DNS over HTTPS, and the background GitHub release check at startup.
On Linux, the app merges an existing `~/.config/Fisalia Cantarella/Waifu Gallery.conf` into its Flatpak profile on first launch. Existing Flatpak values take priority, favorites are merged by provider/post ID, and the legacy file is left unchanged.

## Features

- Random browsing, tag search, paged results, zoom/pan, favorites, downloads, and media information.
- Search autocomplete queries provider tag APIs after a 300 ms debounce, shows locally cached provider/tag-prefix results immediately, and refreshes cache entries after 24 hours. Recent searches appear when the search field is clicked or edited; click a suggestion to search immediately or its trailing X to remove a history entry. Suggestion data is stored separately from the favorite image cache.
- Manage provider keyword cache and recent searches in separate Settings → General → Keyword cache and Search history pages; both can be cleared independently or together.
- With provider set to All, Search merges deduplicated results from eligible providers for each page, while Random selects by the first successful metadata response and loads the preview asynchronously, trying another provider if that preview fails. Selecting a specific provider keeps requests on that provider.
- Danbooru, yande.re, Gelbooru, and Rule34.xxx providers; Gelbooru and Rule34.xxx require provider credentials.
- SFW/NSFW rating, male-only and gore filters, optional AI-generated post filtering, custom blocked tags, image/video selection, PNG-only filtering, and configurable video stream resolution. PNG Only requests PNG files; transparency depends on the individual file. AI filtering uses provider tags (`ai-generated`, `ai-assisted`, and underscore variants); untagged posts may remain visible.
- Video play/pause, seeking, volume/mute, buffering and playback-error feedback, and fullscreen controls.
- Display settings can automatically load the original-resolution image after showing its preview; the manual full-image button is hidden while this option is on and remains available when it is off.
- Resizable application-styled Settings, Favorites, and Downloads windows, plus an in-app release-notes prompt when an update is available.
- Settings → Providers → Status connection checks each provider API and displays its HTTP response or a concise timeout, connection, TLS, or request error.
- Favorites thumbnails that fail to load show a short reason, such as Timeout or Network error; the full failure detail is available in the tooltip.
- Favorites can be ordered newest-to-oldest or oldest-to-newest from the top-right filter button. Favorite thumbnails are cached locally by default; toggle caching, view disk usage, or clear the cache under Settings → General → Image cache. Turning caching off stops disk reads and writes but keeps existing files until cleared.
- Settings content adapts to the window size, and long image-viewer error messages wrap instead of being clipped.
- Right-click a favorite for Download, Select image/Deselect image, or Remove from favorites. Selecting an image reveals icon actions for selecting all, deleting selected favorites, and downloading them. Clicking Select all again clears the selection and hides the actions. Downloading selected favorites asks for Yes/No confirmation before queuing. Bulk downloads skip existing destination files, already queued paths, previously downloaded post IDs, and legacy `waifu_<post_id>` filenames.
- The Favorites image count is shown in the window footer. Downloading from Favorites queues the file without automatically opening Downloads.
- Downloads use searchable character/series names when categorized or compound tags are available, plus a stable short post code. The history, including saved file paths, is retained locally across app restarts; active and queued downloads stay above completed items. Failed downloads can be retried per file or together from the Downloads window's top-right menu, which clears visible history but keeps the completed-post index.
- Optional process-local DoH using Cloudflare, Cloudflare Security/Family, Google Public DNS, AdGuard DNS, or a custom RFC 8484 endpoint.
- Safety & Privacy settings with an optional guardian PIN, maximum rating and allowed-tag policy, plus a separate PIN lock for Favorites. PINs are salted and hashed locally; failed attempts trigger a cooldown.
- Dark, Light, System, and OLED Dark themes.
- Encrypted, cross-platform user data export/import for favorites, provider credentials, and portable preferences.

The application filters content only by provider metadata and tags. Follow each provider's usage rules. Credentials are stored in the user's QSettings profile and are not encrypted by the application.
Parental controls and the Favorites lock are in-app restrictions, not tamper-proof OS controls. Rating and allowed-tag rules depend on provider metadata and cannot guarantee that every post is correctly labeled or protect files downloaded outside the app.

## Encrypted user data backup

Open Settings → Backup & Restore and choose the separate Export or Import page. Linux exports include favorites, Gelbooru and Rule34.xxx credentials, the current theme, and portable preferences (provider/rating, search and content filters including the AI-generated filter, custom search terms, DoH, media filter, ambient mode, and video resolution). During import, choose which included sections to restore; unselected data remains unchanged. Download folders, safety PINs/policies, and window state are excluded.

The version 2 format is shared with Windows and Android, records included sections, and uses PBKDF2-HMAC-SHA256 with 600,000 iterations and AES-256-GCM; version 1 backups remain importable. Choose a passphrase of at least 8 characters and keep it safe; it cannot be recovered. PINs and parental policy are device-local and excluded from backups. If favorites are included, choose **Add new** to keep existing favorites and add unique images, or **Replace all** to replace the favorites list. Existing provider credentials are kept; backup credentials fill accounts that are not configured yet. Included portable preferences are imported, while unselected sections and the current download folder are retained. Only the exported file is encrypted; credentials remain in the platform's existing QSettings storage.
Export and import use app-styled passphrase/confirmation dialogs and the application's own file browser instead of operating-system dialogs.

## UI behavior and troubleshooting

- Search result cards display the media only, with no post title. Changing pages clears the previous cards while the new page loads.
- The toolbar download action is hidden on Search results until a media item is opened.
- Small provider thumbnails are scaled to the search card's preview area rather than left at their original tiny pixel size.
- Zoomed images remain pannable by dragging; scrollbars stay hidden. Search, Favorites, and Media Info use thin capsule scrollbars.
- Video buffering shows a centered spinner without a surrounding card. Player controls and progress use gray accents without the purple outline.
- Provider notices use a gray capsule background without the purple outline.
- The bottom media footer shows `16 images, 4 videos`-style counts on Search results. For an image in Random or a Search/Favorites detail, both manual and automatic loading show `Load Full Image` with animated dots, followed by the full dimensions when complete. Before loading, manual mode shows only the preview dimensions; automatic mode shows `Load full size...` without full dimensions. Refreshing, replacing media, or leaving those views clears it. Media Info includes provider and rating. Favorites stays open while browsing its images.
- Main, Favorites, Settings, Downloads, and other app windows follow the focused window in the stacking order.
- App windows remember their sizes and provide minimize controls. Resizing Favorites avoids rebuilding its tiles or repeatedly scanning thumbnails; the main image uses a fast preview during resizing and restores final scaling when resizing settles. Closing the main window also closes its open dialogs.
- The Back button is hidden while viewing a favorite. Download history uses compact, unboxed rows with newest downloads at the top, progress/status, a cancel action for active transfers, and a folder action for saved files; the application icon is retained.

For a reproducible bug report, include Linux distribution/desktop session (Wayland or X11), image or video, steps, and a screenshot or exact error. UI implementation lives in `waifu_gallery/ui/`; keep behavior aligned with `../windows/waifu_gallery/ui/`. Check changes with `python -m compileall waifu_gallery/ui` and `git diff --check`.

## Linux 0.1.11

### Fixes

- **Fullscreen:** use the Linux window manager's fullscreen state and active-screen geometry so image and video views fill the monitor.
- **Video player:** improved playback controls and buffering feedback.
- **Settings UI:** fixed desktop Settings layout and ambient-mode toggle behavior.

### New features

- **Safety & Privacy:** optional guardian PIN, parental maximum-rating and allowed-tag controls, plus a separate PIN lock for Favorites.
- **Themes:** OLED Dark is available alongside Dark, Light, and System.
- **Downloads:** history retains each saved file's path across restarts and can be cleared from the Downloads window.
- **Encrypted backups:** version 2 exports include section metadata and the current theme; imports can preserve unselected sections and still accept version 1 backups.
- Linux 0.1.11 release assets include AppImage and Flatpak bundles for x86_64. Verify playback and resizing on the target desktop; codec support depends on the system/runtime.

## Linux 0.1.8

- **Search fix:** editing a query now cancels a pending automatic open from previous results, preventing a media viewer from opening unexpectedly after a refresh.
- **Video thumbnail fix:** the play badge is attached to its thumbnail rather than shown as a separate popup.
- **Downloads:** added a cancel button for active downloads and clearer filename, status, and progress rows.
- **Favorites and media details:** search results show separate image/video totals; favorite details no longer show a redundant Back button, and image details include rating and resolution.
- **Encrypted backups:** added app-styled passphrase prompts and an in-app file browser for exporting and importing cross-platform backups.
- Linux runtime and packaging still require verification on a Linux desktop; no Linux release artifact is included.

## Linux 0.1.17

- **About:** size the app logo within its label so it is not clipped.
- **Random browsing:** restore the Download action when opening random images and videos.
- Linux update tag: `linux-v0.1.17`. The platform manifest advances only after the release assets are verified.

## Linux 0.1.20

- **Favorites:** group the sort choices under a dedicated Time submenu beside Media type.
- **Backup and restore:** show a clear import confirmation followed by a separate Add new/Replace all favorites choice; skip duplicate images using post IDs, checksums, and image URLs.
- **Settings:** keep Keyword cache and Search history cards compact instead of stretching their contents across the whole window.
- Linux source version: 0.1.20.
- Published as [`linux-v0.1.20`](https://github.com/calestinfisalia/WaifuGallery/releases/tag/linux-v0.1.20) with [AppImage](https://github.com/calestinfisalia/WaifuGallery/releases/download/linux-v0.1.20/Waifu-Gallery-0.1.20-x86_64.AppImage) and [Flatpak](https://github.com/calestinfisalia/WaifuGallery/releases/download/linux-v0.1.20/Waifu-Gallery-0.1.20-x86_64.flatpak) assets.

## Linux 0.1.18

- **Filters:** optionally hide provider posts tagged `ai-generated` or `ai-assisted`; untagged posts may remain visible.
- **About and updates:** center the About app logo and reduce the update-dialog mascot size.
- Linux update tag: `linux-v0.1.18`; Windows and Android versions are unchanged.

## Linux 0.1.19

- **AI labels:** show an AI badge on tagged image and video media in Random, Search, and detail views.
- **Fullscreen:** image fullscreen hides the ambient background, matching video fullscreen.
- **Media Info:** arrange tags in two columns.
- **Typography:** set a consistent regular body weight and soften headings for Linux font fallbacks.
- Published as `linux-v0.1.19` with x86_64 AppImage and Flatpak assets; the update feed now points to this release.

## Linux 0.1.16

- **License:** Linux builds from this source are licensed under GNU GPL version 3 or later. The AppImage and Flatpak must include the full license text.
- **Preview quality:** prefer medium provider samples for sharper initial image display.
- **Favorites:** bulk download now asks for Yes/No confirmation before adding all selected favorites to the queue.
- Linux 0.1.16 packages are published in the compatibility release `v0.1.16`. Current Linux releases use platform-specific tags; see the repository [release guide](../RELEASE_UPDATE.md).

## Linux source 0.1.15 (skipped)

- The 0.1.15 Linux package will not be published; Linux moves from the published 0.1.12 package to 0.1.16.

## Linux 0.1.13

- **Updates:** the app now checks the Linux-specific release entry in the repository update manifest, independent of Windows and Android versions.
- The 0.1.13 source build was superseded before publication; see the current source status above.

## Linux 0.1.12

- **Flatpak compatibility:** build Python and frozen extensions against the Flatpak 24.08 SDK glibc baseline and bundle the Kerberos libraries required by Qt Multimedia.
- **User data:** migrate existing non-sandbox QSettings data into the Flatpak profile without deleting the original profile; merge favorites and preserve settings already present in Flatpak.
- Linux packages are published for x86_64. Windows installers will be added to the release separately.

## Linux 0.1.10

- **Settings:** renamed **Backup & Data** to **Backup & Restore**.
- Linux runtime and packaging still require verification on a Linux desktop; no Linux release artifact is included.

## Linux 0.1.9

- **Search:** prevent a full-text auto-selection when the search field receives focus, while keeping Ctrl+A available.
- **Media Type menu:** reduce the submenu width.
- The Linux updater still provides release notes only; Linux packages are not downloaded or installed automatically.
- Linux runtime and packaging still require verification on a Linux desktop; no Linux release artifact is included.

## Run from source

Use Python 3.10 or newer and make sure your distribution has Python venv support installed. From this directory, run:

```bash
bash ./run.sh
```

The script creates `.venv`, installs `requirements.txt`, and starts the application. It does not create an AppImage or Flatpak.

## Packaging

Build AppImage and Flatpak packages from a Linux environment. The build host
needs Python 3.10+, `python3-venv`, Flatpak, Flatpak Builder, `appimagetool`,
ImageMagick (`magick`), `ldconfig`, and the Kerberos runtime libraries (`krb5`).
PyInstaller runs inside Flatpak SDK 24.08 so its Python extensions use a glibc
compatible with the app runtime. Before the first build, configure Flathub and
install the 24.08 runtime and SDK in the user installation:

```bash
flatpak remote-add --user --if-not-exists flathub https://flathub.org/repo/flathub.flatpakrepo
flatpak install --user flathub org.freedesktop.Platform//24.08 org.freedesktop.Sdk//24.08
```

From this directory, run:

```bash
bash ./release.sh
```

The script reads the version from `pyproject.toml`, builds both packages, and
writes them to `~/releases/waifu-gallery/` by default, keeping the large
artifacts off a Windows-mounted repository drive. Its Python environment, pip
cache, and staging files use Linux's temporary directory and are removed after
the build. To save the release files somewhere else, set `RELEASE_OUTPUT_DIR`,
for example:

```bash
RELEASE_OUTPUT_DIR="$HOME/releases/waifu-gallery" bash ./release.sh
```

Flatpak requests network access for providers and home-directory access to
preserve the app's existing download and backup file access.

Build and verify the release on Linux before distribution, including image and
video playback, image saving, window resizing, DNS over HTTPS, and provider
access. For wider Linux compatibility, build on an older supported
distribution and test the resulting artifacts on the target distributions.

## License and credits

Starting with this source revision, original Waifu Gallery application code is licensed under the repository [GNU GPL version 3 or later](../LICENSE). Versions published before this license change remain under their included MIT license. Toolbar SVGs retain their Lucide/Feather notices in `waifu_gallery/assets/LUCIDE-LICENSE.txt`. Artwork and provider images retain their creators' rights.
