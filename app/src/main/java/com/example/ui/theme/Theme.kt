package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class AppThemeColor { EMERALD, BLUE, PURPLE, CRIMSON }

private val EmeraldLight = lightColorScheme(
  primary = Color(0xFF006C4C),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFF89F8C7),
  onPrimaryContainer = Color(0xFF002114),
  secondary = Color(0xFF4C6357),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFCFE9D8),
  onSecondaryContainer = Color(0xFF092015),
  tertiary = Color(0xFF3B636B),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFBFE8F2),
  onTertiaryContainer = Color(0xFF001F25)
)

private val EmeraldDark = darkColorScheme(
  primary = Color(0xFF6CDBAC),
  onPrimary = Color(0xFF003824),
  primaryContainer = Color(0xFF005137),
  onPrimaryContainer = Color(0xFF89F8C7),
  secondary = Color(0xFFB3CCBE),
  onSecondary = Color(0xFF1F352A),
  secondaryContainer = Color(0xFF354B40),
  onSecondaryContainer = Color(0xFFCFE9D8),
  tertiary = Color(0xFFA3CCD5),
  onTertiary = Color(0xFF03353D),
  tertiaryContainer = Color(0xFF214B54),
  onTertiaryContainer = Color(0xFFBFE8F2)
)

private val BlueLight = lightColorScheme(
  primary = Color(0xFF0061A4),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD1E4FF),
  onPrimaryContainer = Color(0xFF001D36),
  secondary = Color(0xFF535F70),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFD6E3F7),
  onSecondaryContainer = Color(0xFF101C2B),
  tertiary = Color(0xFF6B5778),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFF2DAFF),
  onTertiaryContainer = Color(0xFF251431)
)

private val BlueDark = darkColorScheme(
  primary = Color(0xFF9EC9FF),
  onPrimary = Color(0xFF003258),
  primaryContainer = Color(0xFF00497D),
  onPrimaryContainer = Color(0xFFD1E4FF),
  secondary = Color(0xFFBBC7DB),
  onSecondary = Color(0xFF253140),
  secondaryContainer = Color(0xFF3B4858),
  onSecondaryContainer = Color(0xFFD6E3F7),
  tertiary = Color(0xFFD7BEE4),
  onTertiary = Color(0xFF3B2947),
  tertiaryContainer = Color(0xFF523F5F),
  onTertiaryContainer = Color(0xFFF2DAFF)
)

private val CrimsonLight = lightColorScheme(
  primary = Color(0xFF904A45),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFFFDAD6),
  onPrimaryContainer = Color(0xFF3B0907),
  secondary = Color(0xFF775754),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFFFDAD6),
  onSecondaryContainer = Color(0xFF2C1513),
  tertiary = Color(0xFF715C3E),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFFEDFA8),
  onTertiaryContainer = Color(0xFF261A03)
)

private val CrimsonDark = darkColorScheme(
  primary = Color(0xFFFFB4AB),
  onPrimary = Color(0xFF571E1C),
  primaryContainer = Color(0xFF733430),
  onPrimaryContainer = Color(0xFFFFDAD6),
  secondary = Color(0xFFE7BDB9),
  onSecondary = Color(0xFF442927),
  secondaryContainer = Color(0xFF5D3F3D),
  onSecondaryContainer = Color(0xFFFFDAD6),
  tertiary = Color(0xFFDFC38E),
  onTertiary = Color(0xFF3F2E14),
  tertiaryContainer = Color(0xFF584428),
  onTertiaryContainer = Color(0xFFFEDFA8)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  colorSchemeKey: AppThemeColor = AppThemeColor.EMERALD,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    else -> {
      when (colorSchemeKey) {
        AppThemeColor.EMERALD -> if (darkTheme) EmeraldDark else EmeraldLight
        AppThemeColor.BLUE -> if (darkTheme) BlueDark else BlueLight
        AppThemeColor.PURPLE -> if (darkTheme) darkColorScheme() else lightColorScheme()
        AppThemeColor.CRIMSON -> if (darkTheme) CrimsonDark else CrimsonLight
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
