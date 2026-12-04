package com.example.recipeorganizer.ui.theme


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

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = BotanicalNight,
    secondary = CrispLettuce,
    tertiary = SpringFern,


    background = WarmPorcelain,
    surface = WarmPorcelain,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = DarkPlum,
    onBackground = BotanicalNight,
    onSurface = BotanicalNight,
    onSurfaceVariant = BotanicalNight,

    primaryContainer = SpringFern,
    onPrimaryContainer = BotanicalNight,
    tertiaryContainer = WonderLust,
    onTertiaryContainer = DarkPlum,

    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PorcelainLow,
    surfaceContainer = PorcelainMedium,
    surfaceContainerHigh = PorcelainHigh,
    surfaceContainerHighest = PorcelainHighest,

    error = IncubationRed,
    onError = Color.White


)

@Composable
fun RecipeOrganizerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
        shapes = RecipeShapes
    )
}