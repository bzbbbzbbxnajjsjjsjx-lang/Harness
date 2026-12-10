package io.github.aedev.flow.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Simplified theme modes for the starter template.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    MATERIAL_YOU,
}

/**
 * Theme variant (light/dark).
 */
enum class ThemeVariant {
    LIGHT,
    DARK,
}

fun ThemeMode.defaultVariant(): ThemeVariant =
    when (this) {
        ThemeMode.LIGHT -> ThemeVariant.LIGHT
        else -> ThemeVariant.DARK
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FlowTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themeVariant: ThemeVariant = ThemeVariant.DARK,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.MATERIAL_YOU -> isSystemInDarkTheme()
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        themeMode == ThemeMode.MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            when (themeVariant) {
                ThemeVariant.LIGHT -> dynamicLightColorScheme(context)
                ThemeVariant.DARK -> dynamicDarkColorScheme(context)
            }
        }
        isDark -> darkColorScheme()
        else -> lightColorScheme()
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}
