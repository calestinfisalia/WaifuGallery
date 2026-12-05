import os
import unittest
from unittest.mock import Mock

os.environ.setdefault("QT_QPA_PLATFORM", "offscreen")

from PySide6.QtWidgets import QApplication

from waifu_gallery.data_backup import create_payload, normalize_payload
from waifu_gallery.models import ImagePost
from waifu_gallery.providers import BooruCatalog
from waifu_gallery.ui.main_window import MainWindow


class DownloadFilenameTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.app = QApplication.instance() or QApplication([])

    def _window_stub(self):
        owner = Mock()
        owner.settings.get.return_value = "/tmp/downloads"
        owner._download_name_slug = MainWindow._download_name_slug
        owner._compound_character_tag = MainWindow._compound_character_tag
        return owner

    def test_filename_uses_compound_character_series_and_stable_post_code(self):
        post = ImagePost(
            post_id="rule34-456",
            provider="Rule34.xxx",
            image_url="https://example.com/image.jpeg?size=original",
            preview_urls=(),
            rating="q",
            tags=frozenset({
                "business_suit",
                "kafka_(honkai:_star_rail)",
            }),
            character_tags=("honkai_(series)",),
            series_tags=("honkai_star_rail",),
        )
        owner = self._window_stub()

        first_path = MainWindow._default_download_path(owner, post)
        same_post_path = MainWindow._default_download_path(owner, post)

        self.assertRegex(
            first_path.name,
            r"^waifu-kafka-honkai-star-rail-[0-9a-f]{10}\.jpeg$",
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

        path = MainWindow._default_download_path(self._window_stub(), post)

        self.assertEqual(
            path.name,
            "waifu-seed-zenless-zone-zero-bdfaf15952.png",
        )

    def test_filename_does_not_guess_from_untyped_generic_tags(self):
        post = ImagePost(
            post_id="rule34-789",
            provider="Rule34.xxx",
            image_url="https://example.com/image.jpg",
            preview_urls=(),
            rating="q",
            tags=frozenset({"business_suit", "braided_ponytail"}),
        )

        path = MainWindow._default_download_path(self._window_stub(), post)

        self.assertRegex(path.name, r"^waifu-rule34-xxx-[0-9a-f]{10}\.jpg$")

    def test_provider_normalization_keeps_character_and_series_categories(self):
        post = BooruCatalog._normalize(
            {
                "id": 123,
                "file_url": "https://example.com/image.jpg",
                "tag_string_character": "kafka_(honkai_star_rail)",
                "tag_string_copyright": "honkai_star_rail",
            },
            "Danbooru",
        )

        self.assertIsNotNone(post)
        self.assertEqual(post.character_tags, ("kafka_(honkai_star_rail)",))
        self.assertEqual(post.series_tags, ("honkai_star_rail",))

    def test_backup_keeps_character_and_series_tags_on_favorites(self):
        favorite = {
            "post_id": "rule34-456",
            "provider": "Rule34.xxx",
            "image_url": "https://example.com/image.jpg",
            "character_tags": ["kafka"],
            "series_tags": ["honkai_star_rail"],
        }

        class Settings:
            use_doh = False

            def get(self, key, default=None):
                return {"favorites/posts": [favorite]}.get(key, default)

        payload = create_payload(Settings(), sections=("favorites",))

        self.assertEqual(payload["favorites"][0]["character_tags"], ["kafka"])
        self.assertEqual(payload["favorites"][0]["series_tags"], ["honkai_star_rail"])
        normalized = normalize_payload(payload)
        self.assertEqual(
            normalized["favorites"][0]["character_tags"],
            ["kafka"],
        )
