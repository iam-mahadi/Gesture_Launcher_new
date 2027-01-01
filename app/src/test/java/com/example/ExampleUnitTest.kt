package com.mahadi.gesturelauncher

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun getCommandKey_formatsAndIsolatesZones() {
    assertEquals("additional_runner_cmd_bottom_single_tap", ShizukuRunnerManager.getCommandKey("bottom", "single_tap"))
    assertEquals("additional_runner_cmd_top_long_press", ShizukuRunnerManager.getCommandKey("top", "long_press"))
    assertEquals("additional_runner_cmd_left_swipe_right", ShizukuRunnerManager.getCommandKey("left", "swipe_right"))
    assertEquals("additional_runner_cmd_right_double_tap", ShizukuRunnerManager.getCommandKey("right", "double_tap"))

    val keys = setOf(
      ShizukuRunnerManager.getCommandKey("bottom", "long_press"),
      ShizukuRunnerManager.getCommandKey("top", "long_press"),
      ShizukuRunnerManager.getCommandKey("left", "long_press"),
      ShizukuRunnerManager.getCommandKey("right", "long_press")
    )
    assertEquals(4, keys.size)
  }

  @Test
  fun clampProgress_boundsValuesCorrectly() {
    assertEquals(0, SliderUtils.clampProgress(-10, 350))
    assertEquals(0, SliderUtils.clampProgress(0, 350))
    assertEquals(200, SliderUtils.clampProgress(200, 350))
    assertEquals(350, SliderUtils.clampProgress(350, 350))
    assertEquals(350, SliderUtils.clampProgress(500, 350))
    assertEquals(0, SliderUtils.clampProgress(10, -5))
  }

  @Test
  fun clampFloat_boundsEdgeZoneGeometryValues() {
    assertEquals(1f, SliderUtils.clampFloat(-2f, 1f, 50f), 0.001f)
    assertEquals(20f, SliderUtils.clampFloat(20f, 1f, 50f), 0.001f)
    assertEquals(50f, SliderUtils.clampFloat(75f, 1f, 50f), 0.001f)

    assertEquals(-40f, SliderUtils.clampFloat(-60f, -40f, 40f), 0.001f)
    assertEquals(0f, SliderUtils.clampFloat(0f, -40f, 40f), 0.001f)
    assertEquals(40f, SliderUtils.clampFloat(80f, -40f, 40f), 0.001f)
  }

  @Test
  fun delayMsToProgress_andBack_respectsOffsetsAndLimits() {
    // Single tap: offset 50ms, range [50..400]
    assertEquals(0, SliderUtils.delayMsToProgress(10, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))
    assertEquals(200, SliderUtils.delayMsToProgress(250, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))
    assertEquals(350, SliderUtils.delayMsToProgress(900, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))
    assertEquals(50, SliderUtils.progressToDelayMs(-5, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))
    assertEquals(250, SliderUtils.progressToDelayMs(200, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))
    assertEquals(400, SliderUtils.progressToDelayMs(999, SliderUtils.SINGLE_TAP_OFFSET_MS, SliderUtils.SINGLE_TAP_MAX_PROGRESS))

    // Double tap window: offset 150ms, range [150..500]
    assertEquals(0, SliderUtils.delayMsToProgress(100, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS))
    assertEquals(150, SliderUtils.delayMsToProgress(300, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS))
    assertEquals(350, SliderUtils.delayMsToProgress(700, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS))
    assertEquals(300, SliderUtils.progressToDelayMs(150, SliderUtils.DOUBLE_TAP_WINDOW_OFFSET_MS, SliderUtils.DOUBLE_TAP_WINDOW_MAX_PROGRESS))

    // Long press: offset 200ms, range [200..1500]
    assertEquals(0, SliderUtils.delayMsToProgress(50, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS))
    assertEquals(300, SliderUtils.delayMsToProgress(500, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS))
    assertEquals(1300, SliderUtils.delayMsToProgress(2500, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS))
    assertEquals(1500, SliderUtils.progressToDelayMs(1500, SliderUtils.LONG_PRESS_OFFSET_MS, SliderUtils.LONG_PRESS_MAX_PROGRESS))
  }

  @Test
  fun prefsKeys_and_gestureActions_contractsMatchExpectedValues() {
    assertEquals("GestureLauncherPrefs", PrefsKeys.PREFS_NAME)
    assertEquals("ShizukuRunnerPrefs", PrefsKeys.RUNNER_PREFS_NAME)
    assertEquals("com.mahadi.gesturelauncher.CONFIG_CHANGED", PrefsKeys.ACTION_CONFIG_CHANGED)
    assertEquals("bottom_threshold_top", PrefsKeys.KEY_BOTTOM_THRESHOLD_TOP)
    assertEquals("top_threshold_height", PrefsKeys.KEY_TOP_THRESHOLD_HEIGHT)
    assertEquals("left_edge_width", PrefsKeys.KEY_LEFT_WIDTH)
    assertEquals("right_edge_width", PrefsKeys.KEY_RIGHT_WIDTH)
    assertEquals(13, GestureActions.ACTION_VALUES.size)
    assertEquals("screen_rotation_toggle", GestureActions.valueAt(GestureActions.indexOf("screen_rotation_toggle")))
    assertEquals(ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER, GestureActions.valueAt(GestureActions.indexOf(ShizukuRunnerManager.ACTION_ADDITIONAL_RUNNER)))
  }

  @Test
  fun quickNotesBoundsClamping_keepsPopupOnScreen() {
    assertEquals(972, NavbarAccessibilityService.computeExpandedQuickNotesWidth(1080))
    assertEquals(0, NavbarAccessibilityService.clampCenteredOffset(100, 1080, 1080))
    assertEquals(54, NavbarAccessibilityService.clampCenteredOffset(500, 1080, 972))
    assertEquals(-54, NavbarAccessibilityService.clampCenteredOffset(-500, 1080, 972))
    assertEquals(20, NavbarAccessibilityService.clampCenteredOffset(20, 1080, 972))

    assertEquals(0, NavbarAccessibilityService.clampTopOriginCoord(-40, 2400, 140))
    assertEquals(800, NavbarAccessibilityService.clampTopOriginCoord(800, 2400, 140))
    assertEquals(2260, NavbarAccessibilityService.clampTopOriginCoord(2600, 2400, 140))
  }
}
