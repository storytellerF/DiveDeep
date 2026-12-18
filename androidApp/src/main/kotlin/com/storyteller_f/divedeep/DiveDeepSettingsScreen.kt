package com.storyteller_f.divedeep

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private enum class SettingsPage { Home, Translation, Apps }

internal val LightSettingsColors = lightColorScheme(
    primary = Color(0xFF00666C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4F4F4),
    onPrimaryContainer = Color(0xFF00565B),
    background = Color(0xFFFFFEFC),
    onBackground = Color(0xFF091438),
    surface = Color(0xFFFFFEFC),
    onSurface = Color(0xFF091438),
    surfaceVariant = Color(0xFFF1F5F6),
    onSurfaceVariant = Color(0xFF536173),
    outline = Color(0xFF687887),
    outlineVariant = Color(0xFFDCE4E8),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

internal val DarkSettingsColors = darkColorScheme(
    primary = Color(0xFF78DBDC),
    onPrimary = Color(0xFF003638),
    primaryContainer = Color(0xFF004F53),
    onPrimaryContainer = Color(0xFFA4F0F0),
    background = Color(0xFF101A1E),
    onBackground = Color(0xFFE7F1F2),
    surface = Color(0xFF101A1E),
    onSurface = Color(0xFFE7F1F2),
    surfaceVariant = Color(0xFF203035),
    onSurfaceVariant = Color(0xFFB7C7CC),
    outline = Color(0xFF91A5AD),
    outlineVariant = Color(0xFF3D5057),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
internal fun DiveDeepSettingsScreen(
    enabled: Boolean,
    config: TranslationConfig,
    blockedPackages: Set<String>,
    appEntries: List<AppEntry>,
    llmdAuthorizationMessage: SettingsFeedback?,
    onToggle: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onSaveConfig: (TranslationConfig) -> Unit,
    onAuthorizeLlmd: (LlmdTarget) -> Unit,
    onPackageBlockedChange: (String, Boolean) -> Unit,
) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Home) }
    // Keep the unsaved form alive when visiting the home screen or application list.
    val draft = remember(config) { TranslationSettingsDraft(config) }
    BackHandler(enabled = page != SettingsPage.Home) { page = SettingsPage.Home }

    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkSettingsColors else LightSettingsColors) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                    when (page) {
                        SettingsPage.Home -> SettingsHome(
                            enabled = enabled,
                            config = config,
                            blockedCount = blockedPackages.size,
                            onToggle = onToggle,
                            onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                            onOpenTranslation = { page = SettingsPage.Translation },
                            onOpenApps = { page = SettingsPage.Apps },
                        )
                        SettingsPage.Translation -> {
                            SettingsPageHeader("翻译服务") { page = SettingsPage.Home }
                            TranslationSettings(
                                draft = draft,
                                authorizationMessage = llmdAuthorizationMessage,
                                onSaveConfig = onSaveConfig,
                                onAuthorizeLlmd = onAuthorizeLlmd,
                            )
                        }
                        SettingsPage.Apps -> {
                            SettingsPageHeader("应用排除") { page = SettingsPage.Home }
                            AppExclusions(appEntries, blockedPackages, onPackageBlockedChange)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPageHeader(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "返回首页")
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

internal data class SettingsFeedback(val text: String, val isError: Boolean = false)

internal data class AppEntry(val label: String, val packageName: String)

@Preview(widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun DiveDeepSettingsPreview() {
    DiveDeepSettingsScreen(
        enabled = false,
        config = TranslationConfig(),
        blockedPackages = emptySet(),
        appEntries = emptyList(),
        llmdAuthorizationMessage = null,
        onToggle = {},
        onOpenAccessibilitySettings = {},
        onSaveConfig = {},
        onAuthorizeLlmd = {},
        onPackageBlockedChange = { _, _ -> },
    )
}
