package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.ThemeStyle

val IncomeGreen = Color(0xFF147D4B)
val IncomeGreenDark = Color(0xFF52D18A)
val ExpenseRed = Color(0xFFC23030)
val ExpenseRedDark = Color(0xFFF27979)
val GoldAccent = Color(0xFFB77B14)
val GoldAccentDark = Color(0xFFE5B44D)

fun buildColorScheme(style: ThemeStyle, darkTheme: Boolean): ColorScheme {
    return when (style) {
        ThemeStyle.EMERALD -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF5ED4A5),
                onPrimary = Color(0xFF06261B),
                primaryContainer = Color(0xFF17362C),
                onPrimaryContainer = Color(0xFFC7F5E0),
                secondary = Color(0xFF8FB8A9),
                onSecondary = Color(0xFF0D231C),
                secondaryContainer = Color(0xFF1D2B26),
                onSecondaryContainer = Color(0xFFD6EAE2),
                tertiary = GoldAccentDark,
                onTertiary = Color(0xFF2D1E00),
                background = Color(0xFF111413),
                onBackground = Color(0xFFF1F4F2),
                surface = Color(0xFF181C1A),
                onSurface = Color(0xFFF1F4F2),
                surfaceVariant = Color(0xFF222725),
                onSurfaceVariant = Color(0xFFB4BEB9),
                outline = Color(0xFF444D49),
                outlineVariant = Color(0xFF2D3431)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF145C46),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDCF2E8),
                onPrimaryContainer = Color(0xFF0A2A1F),
                secondary = Color(0xFF2C6E58),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE6EFEA),
                onSecondaryContainer = Color(0xFF102820),
                tertiary = GoldAccent,
                onTertiary = Color.White,
                background = Color(0xFFF6F7F5),
                onBackground = Color(0xFF101513),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF101513),
                surfaceVariant = Color(0xFFECEFE9),
                onSurfaceVariant = Color(0xFF47524D),
                outline = Color(0xFFAEB8B2),
                outlineVariant = Color(0xFFDDE2DC)
            )
        }

        ThemeStyle.LEAVES -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF72C697),
                onPrimary = Color(0xFF072816),
                primaryContainer = Color(0xFF193524),
                onPrimaryContainer = Color(0xFFCDEFD9),
                secondary = Color(0xFF9AC5AC),
                tertiary = GoldAccentDark,
                background = Color(0xFF111512),
                onBackground = Color(0xFFF0F4F1),
                surface = Color(0xFF181D19),
                onSurface = Color(0xFFF0F4F1),
                surfaceVariant = Color(0xFF222923),
                onSurfaceVariant = Color(0xFFB2BFB5),
                outline = Color(0xFF444E46),
                outlineVariant = Color(0xFF2D352E)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF2B6146),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE1F0E6),
                onPrimaryContainer = Color(0xFF0C2619),
                secondary = Color(0xFF437A5E),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE9F2EC),
                onSecondaryContainer = Color(0xFF163324),
                tertiary = Color(0xFF8C694D),
                background = Color(0xFFF5F7F4),
                onBackground = Color(0xFF121713),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF121713),
                surfaceVariant = Color(0xFFEAEFEA),
                onSurfaceVariant = Color(0xFF49564B),
                outline = Color(0xFFB0BCB2),
                outlineVariant = Color(0xFFDCE3DC)
            )
        }

        ThemeStyle.SEA -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF5DC4CA),
                onPrimary = Color(0xFF042629),
                primaryContainer = Color(0xFF153236),
                onPrimaryContainer = Color(0xFFC9EFF2),
                secondary = Color(0xFF8ABFC4),
                tertiary = GoldAccentDark,
                background = Color(0xFF101416),
                onBackground = Color(0xFFF0F4F6),
                surface = Color(0xFF161C1F),
                onSurface = Color(0xFFF0F4F6),
                surfaceVariant = Color(0xFF20282C),
                onSurfaceVariant = Color(0xFFB0BEC4),
                outline = Color(0xFF424E54),
                outlineVariant = Color(0xFF2B3438)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0E626B),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDDF0F2),
                onPrimaryContainer = Color(0xFF062529),
                secondary = Color(0xFF297882),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE7F2F4),
                onSecondaryContainer = Color(0xFF0B2F34),
                tertiary = Color(0xFFB87054),
                background = Color(0xFFF4F7F8),
                onBackground = Color(0xFF101618),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF101618),
                surfaceVariant = Color(0xFFE7EEF0),
                onSurfaceVariant = Color(0xFF48575B),
                outline = Color(0xFFAEBDC2),
                outlineVariant = Color(0xFFD9E2E5)
            )
        }

        ThemeStyle.MOUNTAINS -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF84B8A8),
                onPrimary = Color(0xFF0A231C),
                primaryContainer = Color(0xFF1D322E),
                onPrimaryContainer = Color(0xFFD2EBE3),
                secondary = Color(0xFFA2B5C7),
                tertiary = Color(0xFFD7B77A),
                background = Color(0xFF111516),
                onBackground = Color(0xFFF0F3F4),
                surface = Color(0xFF181D1F),
                onSurface = Color(0xFFF0F3F4),
                surfaceVariant = Color(0xFF232A2D),
                onSurfaceVariant = Color(0xFFB3BEC2),
                outline = Color(0xFF475257),
                outlineVariant = Color(0xFF2E373B)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF2E5B53),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDFEBE8),
                onPrimaryContainer = Color(0xFF0E2622),
                secondary = Color(0xFF4C6B7A),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE7EEF2),
                onSecondaryContainer = Color(0xFF152933),
                tertiary = Color(0xFF9E7B42),
                background = Color(0xFFF4F6F6),
                onBackground = Color(0xFF121819),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF121819),
                surfaceVariant = Color(0xFFE8ECEE),
                onSurfaceVariant = Color(0xFF4B575B),
                outline = Color(0xFFB1BCC0),
                outlineVariant = Color(0xFFD9E0E3)
            )
        }

        ThemeStyle.DUSK -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFE89F71),
                onPrimary = Color(0xFF341807),
                primaryContainer = Color(0xFF39251D),
                onPrimaryContainer = Color(0xFFFFE4D3),
                secondary = Color(0xFF9EAAD9),
                tertiary = Color(0xFFE4BF76),
                background = Color(0xFF141318),
                onBackground = Color(0xFFF4F1F6),
                surface = Color(0xFF1C1A22),
                onSurface = Color(0xFFF4F1F6),
                surfaceVariant = Color(0xFF282530),
                onSurfaceVariant = Color(0xFFBEB8C9),
                outline = Color(0xFF4E4959),
                outlineVariant = Color(0xFF35313D)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF8C4A32),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFF8E5DC),
                onPrimaryContainer = Color(0xFF331409),
                secondary = Color(0xFF4B5682),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE9ECF5),
                onSecondaryContainer = Color(0xFF171E38),
                tertiary = Color(0xFFB57B32),
                background = Color(0xFFF9F6F4),
                onBackground = Color(0xFF1A161A),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1A161A),
                surfaceVariant = Color(0xFFF0EAE9),
                onSurfaceVariant = Color(0xFF5A5156),
                outline = Color(0xFFC0B6BA),
                outlineVariant = Color(0xFFE4DCE0)
            )
        }

        ThemeStyle.TERRACOTTA -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFE58C71),
                onPrimary = Color(0xFF331108),
                primaryContainer = Color(0xFF3A221B),
                onPrimaryContainer = Color(0xFFFFDFD6),
                secondary = Color(0xFFD9B277),
                tertiary = Color(0xFF7CB08C),
                background = Color(0xFF161211),
                onBackground = Color(0xFFF6F1EF),
                surface = Color(0xFF1E1917),
                onSurface = Color(0xFFF6F1EF),
                surfaceVariant = Color(0xFF2A2320),
                onSurfaceVariant = Color(0xFFC2B4AE),
                outline = Color(0xFF524641),
                outlineVariant = Color(0xFF362D2A)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFA64B32),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFF7E4DE),
                onPrimaryContainer = Color(0xFF341108),
                secondary = Color(0xFFB37A32),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFF5ECE0),
                onSecondaryContainer = Color(0xFF38230A),
                tertiary = Color(0xFF2E7D70),
                background = Color(0xFFF8F6F4),
                onBackground = Color(0xFF1A1412),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1A1412),
                surfaceVariant = Color(0xFFF0EAE6),
                onSurfaceVariant = Color(0xFF5B4D48),
                outline = Color(0xFFC2B4AE),
                outlineVariant = Color(0xFFE5DDD9)
            )
        }

        ThemeStyle.SLATE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF8CB4EA),
                onPrimary = Color(0xFF0A1D36),
                primaryContainer = Color(0xFF1F2A3A),
                onPrimaryContainer = Color(0xFFDCE8FA),
                secondary = Color(0xFFA3B4C9),
                tertiary = Color(0xFFB8A3E3),
                background = Color(0xFF111316),
                onBackground = Color(0xFFF0F2F5),
                surface = Color(0xFF181B20),
                onSurface = Color(0xFFF0F2F5),
                surfaceVariant = Color(0xFF232830),
                onSurfaceVariant = Color(0xFFB0B7C2),
                outline = Color(0xFF454D59),
                outlineVariant = Color(0xFF2D333C)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF2B4360),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE2EAF4),
                onPrimaryContainer = Color(0xFF0F1D2E),
                secondary = Color(0xFF446182),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE9EEF4),
                onSecondaryContainer = Color(0xFF182636),
                tertiary = Color(0xFF5A5EA6),
                background = Color(0xFFF5F6F8),
                onBackground = Color(0xFF11151B),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF11151B),
                surfaceVariant = Color(0xFFE9ECF0),
                onSurfaceVariant = Color(0xFF49525E),
                outline = Color(0xFFB3BAC4),
                outlineVariant = Color(0xFFDCE0E6)
            )
        }
    }
}
