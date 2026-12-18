package com.storyteller_f.divedeep

import android.content.res.Configuration
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsThemeTest {
    @get:Rule
    val compose = createComposeRule()
    private val night = mutableStateOf(false)

    @Test
    fun homeAndPreviewFollowNightMode() {
        showSettings()
        checkModes { colors ->
            checkText("DiveDeep", colors.onSurface)
            checkText("去授权", colors.primary)
            checkText("原文", colors.onSurfaceVariant, colors.surfaceVariant)
            checkText("读懂文字背后的世界。", colors.onPrimaryContainer, colors.surfaceVariant)
        }
    }

    @Test
    fun authorizationErrorFollowsNightModeFromDarkLaunch() {
        night.value = true
        showSettings()
        scrollToText("翻译服务")
        compose.onNodeWithText("翻译服务").performClick()
        checkModes { colors ->
            checkText("选择翻译方式", colors.onSurface)
            checkText("授权失败", colors.error)
        }
    }

    @Test
    fun selectedAppFollowsNightMode() {
        showSettings()
        scrollToText("应用排除")
        compose.onNodeWithText("应用排除").performClick()
        checkModes { colors ->
            scrollToText("Example")
            compose.onNodeWithText("Example").assertIsOn()
            checkText("Example", colors.onSurface)
            checkText("example.app", colors.onSurfaceVariant)
        }
    }

    private fun showSettings() {
        compose.setContent {
            val config = Configuration(LocalConfiguration.current).apply {
                val mode = if (night.value) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or mode
            }
            CompositionLocalProvider(LocalConfiguration provides config) {
                DiveDeepSettingsScreen(
                    enabled = false,
                    config = TranslationConfig(backend = TranslationBackend.LocalLlmdIpc),
                    blockedPackages = setOf("example.app"),
                    appEntries = listOf(AppEntry("Example", "example.app")),
                    llmdAuthorizationMessage = SettingsFeedback("授权失败", isError = true),
                    onToggle = {},
                    onOpenAccessibilitySettings = {},
                    onSaveConfig = {},
                    onAuthorizeLlmd = {},
                    onPackageBlockedChange = { _, _ -> },
                )
            }
        }
    }

    private fun checkModes(checkPage: (ColorScheme) -> Unit) {
        val initial = night.value
        for (dark in listOf(initial, !initial, initial)) {
            compose.runOnIdle { night.value = dark }
            val colors = if (dark) DarkSettingsColors else LightSettingsColors
            val pixels = compose.onRoot().captureToImage().toPixelMap()
            assertEquals(colors.surface, pixels[1, pixels.height / 2])
            checkPage(colors)
        }
    }

    private fun scrollToText(text: String) {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
    }

    private fun checkText(text: String, expected: Color, background: Color? = null) {
        scrollToText(text)
        val results = mutableListOf<TextLayoutResult>()
        val node = compose.onNodeWithText(text, useUnmergedTree = true)
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        val foreground = results.single().layoutInput.style.color
        assertEquals(text, expected, foreground)
        val surface = background ?: if (night.value) DarkSettingsColors.surface else LightSettingsColors.surface
        assertContrast(foreground, surface)
    }

    @Test
    fun buttonAndDisabledFieldTextRemainReadable() {
        for (colors in listOf(LightSettingsColors, DarkSettingsColors)) {
            assertContrast(colors.onSurfaceVariant, colors.surfaceVariant)
            assertContrast(colors.onPrimary, colors.primary)
            assertContrast(colors.onPrimary, colors.onPrimary.copy(alpha = 0.1f).compositeOver(colors.primary))
            assertContrast(colors.primary, colors.onSurface.copy(alpha = 0.1f).compositeOver(colors.surface))
        }
    }

    private fun assertContrast(text: Color, background: Color) {
        val a = text.compositeOver(background).luminance()
        val b = background.luminance()
        val ratio = (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
        assertTrue("Contrast $ratio for $text on $background", ratio >= 4.5)
    }
}
