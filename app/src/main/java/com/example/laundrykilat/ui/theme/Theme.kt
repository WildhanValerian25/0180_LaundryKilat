package com.example.laundrykilat.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Tema terang dengan warna Laundry Kilat (warna dinamis wallpaper dimatikan supaya konsisten)
private val SkemaKilat = lightColorScheme(
    primary = BiruKilat,
    onPrimary = Putih,
    primaryContainer = BiruMuda,
    onPrimaryContainer = BiruTua,
    secondary = Aqua,
    onSecondary = Putih,
    secondaryContainer = AquaMuda,
    onSecondaryContainer = TeksGelap,
    tertiary = KuningPetir,
    onTertiary = TeksGelap,
    tertiaryContainer = KuningMuda,
    onTertiaryContainer = TeksGelap,
    background = Latar,
    onBackground = TeksGelap,
    surface = Putih,
    onSurface = TeksGelap,
    surfaceVariant = Latar,
    onSurfaceVariant = TeksAbu,
    surfaceContainerLowest = Putih,
    surfaceContainerLow = Putih,
    surfaceContainer = Putih,
    surfaceContainerHigh = Putih,
    surfaceContainerHighest = Putih,
    outline = Garis,
    outlineVariant = Garis,
    error = MerahLembut,
    onError = Putih
)

private val BentukKilat = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LaundryKilatTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkemaKilat,
        typography = Typography,
        shapes = BentukKilat,
        content = content
    )
}
