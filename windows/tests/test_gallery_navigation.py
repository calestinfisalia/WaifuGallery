import os
import unittest
from unittest.mock import patch

os.environ.setdefault("QT_QPA_PLATFORM", "offscreen")

from PySide6.QtCore import Qt
from PySide6.QtWidgets import QApplication
from PySide6.QtTest import QTest

from waifu_gallery.ui.main_window import MainWindow


class MemorySettings:
    def get(self, key, default=None):
        return default

    def get_bool(self, key, default=False):
        return default

    def set(self, key, value):
        pass

    @property
    def gelbooru_credentials(self):
        return "", ""

    @property
    def rule34_credentials(self):
        return "", ""

    @property
    def use_doh(self):
        return False

    @property
    def doh_endpoint(self):
        return "https://cloudflare-dns.com/dns-query"

    @property
    def ambient_mode(self):
        return True


class GalleryNavigationTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.app = QApplication.instance() or QApplication([])

    def test_pagination_label_and_controls_fit_at_minimum_window_size(self):
        with (
            patch("waifu_gallery.ui.main_window.AppSettings", return_value=MemorySettings()),
            patch.object(MainWindow, "_check_for_startup_update"),
            patch.object(MainWindow, "_submit"),
        ):
            window = MainWindow()
        self.addCleanup(window.close)
        window.resize(860, 600)
        window.page_label.setText("Page 123 | 50 results")
        window.show()
        self.app.processEvents()
        window.pages.setCurrentWidget(window.gallery_page)
        self.app.processEvents()

        self.assertGreaterEqual(
            window.page_label.width(),
            window.page_label.sizeHint().width(),
        )
        self.assertGreaterEqual(
            window.page_label.height(),
            window.page_label.sizeHint().height(),
        )
        status_bar = window.statusBar()
        self.assertIs(window.footer_widget.parentWidget(), status_bar)
        self.assertIs(window.page_navigation.parentWidget(), window.footer_widget)
        self.assertTrue(window.footer_widget.rect().contains(window.page_navigation.geometry()))
        center_offset = abs(
            window.footer_widget.x()
            + window.page_navigation.geometry().center().x()
            - status_bar.width() // 2
        )
        self.assertLessEqual(center_offset, 12)
        self.assertLessEqual(window.page_navigation.height(), window.footer_widget.height())
        self.assertTrue(window.page_navigation.isVisible())

        window.pages.setCurrentWidget(window.random_page)
        self.assertTrue(window.page_navigation.isHidden())
        window.pages.setCurrentWidget(window.gallery_page)
        self.assertFalse(window.page_navigation.isHidden())

    def test_footer_height_stays_stable_when_image_status_message_shows(self):
        with (
            patch("waifu_gallery.ui.main_window.AppSettings", return_value=MemorySettings()),
            patch.object(MainWindow, "_check_for_startup_update"),
            patch.object(MainWindow, "_submit"),
        ):
            window = MainWindow()
        self.addCleanup(window.close)
        window.show()
        self.app.processEvents()

        window.pages.setCurrentWidget(window.gallery_page)
        self.app.processEvents()
        footer_height = window.statusBar().height()
        window.pages.setCurrentWidget(window.detail_page)
        window.statusBar().showMessage("Image loaded", 3000)
        self.app.processEvents()

        self.assertEqual(window.statusBar().height(), footer_height)
        self.assertEqual(
            window.footer_widget.height(),
            window.page_navigation.minimumHeight(),
        )

    def test_search_history_buttons_and_mouse_buttons_navigate_searches(self):
        with (
            patch("waifu_gallery.ui.main_window.AppSettings", return_value=MemorySettings()),
            patch.object(MainWindow, "_check_for_startup_update"),
            patch.object(MainWindow, "_submit"),
        ):
            window = MainWindow()
        self.addCleanup(window.close)
        with patch.object(window, "load_page") as load_page:
            window.selected_provider = "Danbooru"
            window.search_input.setText("yae miko")
            window.start_search()
            window.selected_provider = "yande.re"
            window.search_input.setText("evelyn")
            window.start_search()
            window.pages.setCurrentWidget(window.gallery_page)

            self.assertFalse(window.title_bar.search_history_back_button.isHidden())
            self.assertLess(
                window.title_bar.navigation_layout.indexOf(
                    window.title_bar.home_button
                ),
                window.title_bar.navigation_layout.indexOf(
                    window.title_bar.search_history_back_button
                ),
            )
            self.assertTrue(window.title_bar.search_history_back_button.isEnabled())
            self.assertFalse(window.title_bar.search_history_forward_button.isEnabled())

            window.title_bar.search_history_back_button.click()
            self.assertEqual(window.current_query, "yae miko")
            self.assertEqual(window.selected_provider, "Danbooru")
            self.assertEqual(window.search_input.text(), "yae miko")
            self.assertTrue(window.title_bar.search_history_forward_button.isEnabled())

            QTest.mouseClick(window.search_input, Qt.MouseButton.ForwardButton)
            self.assertEqual(window.current_query, "evelyn")
            self.assertEqual(window.selected_provider, "yande.re")

            QTest.keyClick(window.search_input, Qt.Key.Key_Back)
            self.assertEqual(window.current_query, "yae miko")
            QTest.keyClick(window.search_input, Qt.Key.Key_Forward)
            self.assertEqual(window.current_query, "evelyn")

            QTest.mouseClick(window.search_input, Qt.MouseButton.BackButton)
            self.assertEqual(window.current_query, "yae miko")
            window.selected_provider = "yande.re"
            window.search_input.setText("furina")
            window.start_search()
            self.assertFalse(window.title_bar.search_history_forward_button.isEnabled())
            self.assertEqual(
                window._search_history_entries,
                [("yae miko", "Danbooru"), ("furina", "yande.re")],
            )
            load_page.assert_called()

    def test_search_history_controls_hide_in_media_detail_and_return_in_gallery(self):
        with (
            patch("waifu_gallery.ui.main_window.AppSettings", return_value=MemorySettings()),
            patch.object(MainWindow, "_check_for_startup_update"),
            patch.object(MainWindow, "_submit"),
        ):
            window = MainWindow()
        self.addCleanup(window.close)

        window.current_query = ""
        window.pages.setCurrentWidget(window.random_page)
        self.assertTrue(window.title_bar.search_history_back_button.isHidden())

        window.current_query = "yae miko"
        window.pages.setCurrentWidget(window.gallery_page)
        self.assertFalse(window.title_bar.search_history_back_button.isHidden())
        self.assertLess(
            window.title_bar.navigation_layout.indexOf(window.title_bar.home_button),
            window.title_bar.navigation_layout.indexOf(
                window.title_bar.search_history_back_button
            ),
        )

        window.pages.setCurrentWidget(window.detail_page)
        self.assertTrue(window.title_bar.search_history_back_button.isHidden())
        self.assertTrue(window.title_bar.search_history_forward_button.isHidden())
        self.assertLess(
            window.title_bar.navigation_layout.indexOf(window.title_bar.home_button),
            window.title_bar.navigation_layout.indexOf(window.back_button),
        )
        self.assertEqual(
            window.back_button.size(),
            window.title_bar.search_history_back_button.size(),
        )
        self.assertEqual(
            window.back_button.iconSize(),
            window.title_bar.search_history_back_button.iconSize(),
        )

        window.pages.setCurrentWidget(window.gallery_page)
        self.assertFalse(window.title_bar.search_history_back_button.isHidden())
        self.assertFalse(window.title_bar.search_history_forward_button.isHidden())

    def test_changing_search_page_clears_search_field_focus(self):
        with (
            patch("waifu_gallery.ui.main_window.AppSettings", return_value=MemorySettings()),
            patch.object(MainWindow, "_check_for_startup_update"),
            patch.object(MainWindow, "_submit"),
        ):
            window = MainWindow()
        self.addCleanup(window.close)
        window.show()
        self.app.processEvents()

        window.current_query = "evelyn"
        window.current_page = 1
        window.pages.setCurrentWidget(window.gallery_page)
        window.next_button.setEnabled(True)
        window.search_input.setFocus()
        self.app.processEvents()
        self.assertTrue(window.search_input.hasFocus())

        QTest.mouseClick(window.next_button, Qt.MouseButton.LeftButton)
        self.app.processEvents()

        self.assertEqual(window.current_page, 2)
        self.assertFalse(window.search_input.hasFocus())


if __name__ == "__main__":
    unittest.main()
