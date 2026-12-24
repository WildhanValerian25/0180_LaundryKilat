package com.example.laundrykilat.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderGradasi
import com.example.laundrykilat.ui.component.IkonBulat
import com.example.laundrykilat.ui.theme.BiruKilat
import com.example.laundrykilat.ui.theme.Garis
import com.example.laundrykilat.ui.theme.Latar

// Header Login/Register: logo petir + judul di atas gradasi biru
@Composable
fun HeaderAuth(judul: String, subjudul: String) {
    HeaderGradasi {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, bottom = 72.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IkonBulat(emoji = "⚡", warnaLatar = Color.White.copy(alpha = 0.18f), ukuran = 72.dp)
            Text(judul, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subjudul, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

// TextField membulat dengan ikon emoji di depan
@Composable
fun KolomInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    emoji: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    pesanError: String? = null // ditampilkan di bawah field (FR-AUTH-02)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Text(emoji) },
        trailingIcon = trailingIcon,
        isError = pesanError != null,
        supportingText = if (pesanError != null) {
            { Text(pesanError) }
        } else null,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BiruKilat,
            unfocusedBorderColor = Garis,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Latar
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
