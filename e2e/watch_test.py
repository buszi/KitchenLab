#!/usr/bin/env python3
"""End-to-end checks of the watch app with the phone app, on two paired emulators. See "The watch app" in README.md."""

import argparse
import re
import sys
import time
import unittest
from pathlib import Path

from app_driver import ALLOW_BUTTON, AppDriver, adb
from app_test import ROOT, AppTest
from mvp_smoke_test import NAPOLETANA, package_of

WATCH_ACTIVITY = "io.buszi.kitchenlab.wear.MainActivity"
WIDGET = "io.buszi.kitchenlab.wear.widget.NextWidgetService"
LARGE, SMALL = 1, 2
ITEM = "watch_item_.+"
RECIPE = ("# Orzotto\nservings: 8\n## Ingredients\n- Barley | 500 g | main\n## Steps\n"
          "1. Stock | Bring the stock to a boil.\n2. Barley | Cook it for 20 min, then fry it for 6 seconds.")

options = argparse.Namespace()


class WatchDriver(AppDriver):
    def start(self, locale: str, font_scale: str = "1.0"):
        self.adb("shell", "settings", "put", "system", "font_scale", font_scale)
        self.adb("shell", "cmd", "locale", "set-app-locales", self.package, "--locales", locale)
        self.adb("shell", "am", "force-stop", self.package)
        self.adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
        self.adb("shell", "am", "start", "-W", "-n", f"{self.package}/{WATCH_ACTIVITY}")

    def scroll_to(self, tag: str):
        """Swipes down to it, since a screen of the watch is opened at its top."""
        for _ in range(12):
            if self.is_shown(tag):
                return
            self.adb("shell", "input", "swipe", "225", "330", "225", "130", "300")
        self.wait_for(tag)

    def tap_match(self, tag: str, seconds: float = 20):
        """Taps the first element whose tag matches a regular expression."""
        query = {"using": "-android uiautomator", "value": f'new UiSelector().resourceIdMatches("{tag}")'}

        def tap() -> bool:
            found = self._call("POST", f"{self.session}/elements", query)
            if found:
                self._call("POST", f"{self.session}/element/{next(iter(found[0].values()))}/click", {})
            return bool(found)

        self.wait_until(tap, tag, seconds)

    def show_widget(self, size: int):
        """Puts the widget next to the watch face in place of any other one of ours, and opens it."""
        self.adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
        component = f"{self.package}/{WIDGET}"
        self._debug("SURFACE", "remove-tile", "--ecn", "component", component)
        self._debug("SURFACE", "add-tile", "--ecn", "component", component, "--ei", "type", str(size))
        time.sleep(1)
        self._debug("SYSUI", "show-tile", "--ei", "index", "0")

    def remove_widget(self):
        self._debug("SURFACE", "remove-tile", "--ecn", "component", f"{self.package}/{WIDGET}")

    def _debug(self, target: str, operation: str, *extras: str):
        self.adb("shell", "am", "broadcast", "-a", f"com.google.android.wearable.app.DEBUG_{target}", "--es", "operation", operation, *extras)

    def seconds_left(self) -> int:
        """The countdown of the widget as it was drawn last. A widget has no test tags."""
        found = []

        def is_there() -> bool:
            found[:] = re.findall(r'text="(?:(\d+):)?(\d+):(\d\d)"', self.source())
            return bool(found)

        self.wait_until(is_there, "the countdown of the widget", 20)
        hours, minutes, seconds = found[0]
        return int(hours or 0) * 3600 + int(minutes) * 60 + int(seconds)

    def picture(self) -> bytes:
        """The middle of the screen, where the widget is and the time isn't."""
        screen = self._screen()
        quarter = screen.width * screen.height
        return screen.pixels[quarter:quarter * 3]

    def expect_shown(self, *texts: str):
        self.wait_until(lambda: all(text in self.source() for text in texts), f"{texts} on the watch", 20)


class WatchTest(AppTest):
    watch: WatchDriver

    @classmethod
    def setUpClass(cls):
        for udid, apk in ((options.udid, options.apk), (options.watch, options.watch_apk)):
            adb(udid, "install", "-r", str(apk))
        cls.app = AppDriver(options.udid, options.appium_url, options.package)
        cls.watch = WatchDriver(options.watch, options.appium_url, options.package)

    @classmethod
    def tearDownClass(cls):
        cls.watch.adb("shell", "settings", "put", "system", "font_scale", "1.0")
        cls.app.quit()
        cls.watch.quit()

    def run(self, result=None):
        problems = len(result.failures) + len(result.errors)
        super().run(result)
        if len(result.failures) + len(result.errors) > problems:
            self.watch.save_screenshot(ROOT / "e2e" / "build" / f"{self._testMethodName}_watch.png")

    def screenshot(self, name: str):
        if options.screenshots:
            time.sleep(1)
            self.watch.save_screenshot(options.screenshots / f"{name}.png")

    def leave_phone_app(self):
        """The watch must also work when the phone app isn't on the screen."""
        self.app.adb("shell", "input", "keyevent", "KEYCODE_HOME")

    def test_cooking_timers_are_controlled_in_english(self):
        self.check_cooking_timers("en-US", "Timers", "Planned", "+1 min")

    def test_cooking_timers_are_controlled_in_polish(self):
        self.check_cooking_timers("pl-PL", "Minutniki", "Zaplanowane", "+1 min")

    def check_cooking_timers(self, locale: str, timers: str, planned: str, minute: str):
        app, watch = self.app, self.watch
        app.start_fresh(locale)
        watch.start(locale)
        watch.wait_for("watch_empty", seconds=20)
        self.screenshot(f"empty-{locale}")
        app.share(RECIPE)
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        app.tap("btn_plan_recipe")
        app.tap("btn_confirm_plan")
        app.tap("btn_cook")
        app.tap("btn_next_step")
        watch.expect_shown(planned, "Orzotto")
        app.tap("cooking_step_2_time_0")
        app.tap(ALLOW_BUTTON)
        app.expect_text("timer_1_title", "Barley")
        watch.expect_shown(timers, "Barley", planned)
        self.screenshot(f"overview-{locale}")
        self.leave_phone_app()

        watch.tap("watch_item_timer/1")
        self.assertRegex(watch.text("watch_remaining"), r"^(20:00|19:\d\d)$")
        self.screenshot(f"timer-{locale}")
        self.assertIn(minute, watch.source())
        watch.tap("watch_button_add_minute/1")
        watch.wait_until(lambda: re.match(r"(21:00|20:\d\d)$", watch.text("watch_remaining")), "another minute on the watch")

        watch.tap("watch_open_on_phone")
        app.wait_for("cooking_step_2_text")
        self.assertRegex(app.text("timer_1_remaining"), r"^20:\d\d$")
        self.leave_phone_app()

        watch.wait_for("watch_item")
        watch.tap("watch_button_stop_timer/1")
        # Its screen closes, since there is no timer any more.
        watch.wait_for("watch_overview")
        self.assertFalse(watch.is_shown("watch_item_timer/1"))
        watch.tap_match(ITEM)
        watch.wait_for("watch_item")
        self.screenshot(f"recipe-{locale}")
        watch.tap("watch_open_on_phone")
        app.wait_for("btn_finish_planned")

    def test_the_phone_knows_the_version_on_the_watch(self):
        app, watch = self.app, self.watch
        app.start_fresh()
        watch.start("en-US")
        dump = watch.adb("shell", "dumpsys", "package", self.watch.package)
        version = re.search(r"versionName=(\S+)", dump).group(1)
        app.tap("section_home")
        app.tap("btn_open_settings")
        app.expect_text("settings_watch", version)

    def test_widget_in_english(self):
        self.check_widget("en-US", "Nothing is planned", "Time’s up")

    def test_widget_in_polish(self):
        self.check_widget("pl-PL", "Nic nie jest zaplanowane", "Czas minął")

    def check_widget(self, locale: str, nothing: str, ended: str):
        app, watch = self.app, self.watch
        app.start_fresh(locale)
        watch.start(locale)
        watch.wait_for("watch_empty", seconds=20)
        self.addCleanup(watch.remove_widget)
        watch.show_widget(LARGE)
        watch.expect_shown(nothing)
        self.screenshot(f"widget-empty-{locale}")
        app.share(RECIPE)
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        app.tap("btn_plan_recipe")
        app.tap("btn_confirm_plan")
        app.tap("btn_cook")
        app.tap("btn_next_step")
        watch.expect_shown("Orzotto")
        self.screenshot(f"widget-planned-{locale}")

        app.tap("cooking_step_2_time_0")
        app.tap(ALLOW_BUTTON)
        app.expect_text("timer_1_title", "Barley")
        watch.expect_shown("Barley")
        left = watch.seconds_left()
        self.assertTrue(20 * 60 - 40 < left <= 20 * 60, left)
        # The text that can be read stays as it was drawn, and only the picture counts down.
        before = watch.picture()
        watch.wait_until(lambda: watch.picture() != before, "the widget to count down", 5)
        self.screenshot(f"widget-timer-{locale}")
        # The nearest one, and what comes after it is up to the watch.
        app.tap("cooking_step_2_time_1")
        watch.expect_shown(ended)
        self.screenshot(f"widget-ended-{locale}")
        app.tap("timer_2_stop")
        watch.wait_until(lambda: ended not in watch.source(), "the timer that ended to disappear", 20)
        self.leave_phone_app()

        x, y = (int(side) // 2 for side in watch.adb("shell", "wm", "size").split()[-1].split("x"))
        watch.adb("shell", "input", "tap", str(x), str(y))
        watch.wait_for("watch_remaining")
        self.assertIn("Barley", watch.source())
        watch.tap("watch_button_stop_timer/1")
        watch.wait_for("watch_overview")

        app.start_fresh(locale)
        app.tap(NAPOLETANA)
        self.save_plan("Pizza Napoletana")
        app.tap("btn_start_baking")
        app.tap("stepper_bake_day_minus")
        app.wait_for("bake_schedule_warning")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        for size in (SMALL, LARGE):
            watch.show_widget(size)
            watch.expect_shown("Pizza Napoletana")
            watch.seconds_left()
            self.screenshot(f"widget-bake-{size}-{locale}")
        self.assertIn("4°C", watch.source())

    def test_bake_and_its_timer_in_english(self):
        self.check_bake("en-US", "Timers", "In progress", "Next steps", "1.0")

    def test_bake_and_its_timer_in_polish_with_large_text(self):
        self.check_bake("pl-PL", "Minutniki", "W toku", "Następne kroki", "1.24")

    def check_bake(self, locale: str, timers: str, active: str, next_steps: str, font_scale: str):
        app, watch = self.app, self.watch
        app.start_fresh(locale)
        app.tap(NAPOLETANA)
        self.save_plan("Watch pizza")
        app.tap("btn_start_baking")
        app.tap("stepper_bake_day_minus")
        app.wait_for("bake_schedule_warning")
        app.tap("btn_confirm_baking")
        watch.start(locale, font_scale)
        watch.expect_shown(active, "Watch pizza")
        app.tap("btn_start_live_timer")
        app.tap(ALLOW_BUTTON)
        app.wait_for("btn_stop_live_timer")
        watch.expect_shown(timers)
        self.screenshot(f"bakes-{locale}")
        self.leave_phone_app()

        watch.tap_match(ITEM)
        self.assertRegex(watch.text("watch_remaining"), r"^(\d+:)?\d+:\d\d$")
        self.screenshot(f"bake-{locale}")
        watch.tap_match("watch_button_stop_session/.+")
        app.wait_until(lambda: "PROMOTED_ONGOING" not in app.notifications(), "the timer to stop on the phone")
        watch.wait_until(lambda: "stop_session" not in watch.source(), "the button to disappear")
        self.assertIn(next_steps, watch.source())
        self.screenshot(f"bake-steps-{locale}")
        watch.tap("watch_open_on_phone")
        app.expect_text("plan_title", "Watch pizza")


def main():
    parser = argparse.ArgumentParser(description="End-to-end checks of the watch app. They delete the data of the test app on the phone.")
    parser.add_argument("--udid", required=True, help="the phone emulator, such as emulator-5588")
    parser.add_argument("--watch", required=True, help="the watch emulator paired with it, such as emulator-5590")
    parser.add_argument("--appium-url", default="http://127.0.0.1:4723")
    parser.add_argument("--apk", type=Path, default=ROOT / "androidApp/build/outputs/apk/trial/androidApp-trial.apk")
    parser.add_argument("--watch-apk", type=Path, default=ROOT / "wearApp/build/outputs/apk/trial/wearApp-trial.apk")
    parser.add_argument("--screenshots", type=Path, help="folder for pictures of the watch")
    parser.add_argument("tests", nargs="*", help="names of single tests to run")
    parser.parse_args(namespace=options)

    for udid in (options.udid, options.watch):
        if not udid.startswith("emulator-"):
            parser.error(f"{udid} isn't an emulator, and these tests delete the app's data.")
    options.package = package_of(options.apk)
    if options.package != package_of(options.watch_apk):
        parser.error("Both apps need the same id to talk to each other.")
    names = [f"WatchTest.{name}" for name in options.tests] or None
    unittest.main(argv=[sys.argv[0]], defaultTest=names, verbosity=2)


if __name__ == "__main__":
    main()
