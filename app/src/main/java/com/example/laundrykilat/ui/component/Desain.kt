package com.example.laundrykilat.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laundrykilat.ui.theme.BiruKilat
import com.example.laundrykilat.ui.theme.BiruTua

val GradasiKilat = Brush.linearGradient(listOf(BiruKilat, BiruTua))

// Header gradasi biru dengan sudut bawah membulat
@Composable
fun HeaderGradasi(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(GradasiKilat),
        content = content
    )
}

// Lingkaran berwarna berisi emoji sebagai ikon
@Composable
fun IkonBulat(emoji: String, warnaLatar: Color, ukuran: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(warnaLatar),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (ukuran.value * 0.45f).sp)
    }
}

// Label kecil berbentuk pil, contoh: "⚡ 3 Jam"
@Composable
fun LabelPil(teks: String, warnaLatar: Color, warnaTeks: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(warnaLatar)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(teks, color = warnaTeks, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun JarakH(lebar: Dp) = Spacer(Modifier.width(lebar))
