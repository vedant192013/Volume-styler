package com.example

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
  fun builtinThemesCatalogHasAtLeast36ThemesAndConceptLabels() {
    val themes = com.example.data.model.BuiltinThemes.allThemes
    assertTrue("Expected at least 36 themes", themes.size >= 36)
    assertTrue(themes.any { it.id == "android_17_concept" && it.conceptTheme })
    assertTrue(themes.any { it.id == "rgb_edge_volume" && it.config.rgbEnabled })
    assertTrue(themes.any { it.id == "ios_26_liquid_glass" })
    assertTrue(themes.any { it.id == "oppo_coloros" })
  }

  @Test
  fun volumeThemeConfigMapRoundTripPreservesOpacityAndRgb() {
    val original = com.example.data.model.VolumeThemeConfig(
      backgroundOpacity = 35,
      rgbEnabled = true,
      rgbMode = com.example.data.model.RgbAnimationMode.AURORA,
      rgbGlowOpacity = 92
    )
    val parsed = com.example.data.model.VolumeThemeConfig.fromMap(original.toFirestoreMap())
    assertEquals(35, parsed.backgroundOpacity)
    assertEquals(true, parsed.rgbEnabled)
    assertEquals(com.example.data.model.RgbAnimationMode.AURORA, parsed.rgbMode)
    assertEquals(92, parsed.rgbGlowOpacity)
  }

  @Test
  fun expressiveSplitAndReferencePresetsRoundTripCleanly() {
    val android17 = com.example.data.model.BuiltinThemes.findById("android_17_concept")
    val m3Light = com.example.data.model.BuiltinThemes.findById("material_3_expressive")
    val nothing = com.example.data.model.BuiltinThemes.findById("nothing_dot_matrix")
    val oneUi9 = com.example.data.model.BuiltinThemes.findById("samsung_one_ui_9_concept")
    val ios27 = com.example.data.model.BuiltinThemes.findById("ios_27_concept")

    assertEquals(com.example.data.model.SliderShape.EXPRESSIVE_SPLIT, android17.config.sliderShape)
    assertEquals(com.example.data.model.SliderShape.EXPRESSIVE_SPLIT, m3Light.config.sliderShape)
    assertFalse(m3Light.config.darkPanelMode)
    assertEquals(com.example.data.model.SliderShape.DOTTED, nothing.config.sliderShape)
    assertEquals(com.example.data.model.PanelShape.SQUIRCLE, oneUi9.config.panelShape)
    assertEquals(com.example.data.model.PanelShape.CAPSULE, ios27.config.panelShape)

    val parsed = com.example.data.model.VolumeThemeConfig.fromMap(android17.config.toFirestoreMap())
    assertEquals(com.example.data.model.SliderShape.EXPRESSIVE_SPLIT, parsed.sliderShape)
  }
}
