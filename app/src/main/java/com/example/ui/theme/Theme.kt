package com.example.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.DarkModeOption
import com.example.model.FontChoice
import com.example.model.ThemeStyle

@Composable
fun AmarHishabTheme(
    themeStyle: ThemeStyle = ThemeStyle.EMERALD,
    darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
    fontChoice: FontChoice = FontChoice.PLUS_JAKARTA,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val isDark = when (darkModeOption) {
        DarkModeOption.SYSTEM -> isSystemInDarkTheme()
        DarkModeOption.LIGHT -> false
        DarkModeOption.DARK -> true
    }
    val colorScheme = buildColorScheme(themeStyle, isDark)
    val typography = buildAppTypography(fontChoice, fontScale)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}

@Composable
fun ThemedBackground(
    themeStyle: ThemeStyle,
    darkModeOption: DarkModeOption,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = when (darkModeOption) {
        DarkModeOption.SYSTEM -> isSystemInDarkTheme()
        DarkModeOption.LIGHT -> false
        DarkModeOption.DARK -> true
    }
    val bgRes = when (themeStyle) {
        ThemeStyle.LEAVES -> R.drawable.img_bg_leaves
        ThemeStyle.SEA -> R.drawable.img_bg_sea
        ThemeStyle.MOUNTAINS -> R.drawable.img_bg_mountains
        ThemeStyle.DUSK -> R.drawable.img_bg_dusk
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (bgRes != null) {
            Image(
                painter = painterResource(id = bgRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (isDark) 0.16f else 0.22f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.72f else 0.62f),
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.56f else 0.48f),
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.78f else 0.68f)
                            )
                        )
                    )
            )
        }
        content()
    }
}
