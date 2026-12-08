package com.example.ternakku.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.theme.HijauMuda
import com.example.ternakku.ui.theme.HijauTua
import com.example.ternakku.ui.theme.MerahMuda
import com.example.ternakku.ui.theme.MerahTua
import com.example.ternakku.util.capitalizeFirst

// Label status hewan: "tersedia" hijau, "terjual" merah.
@Composable
fun StatusChip(status: String, modifier: Modifier = Modifier) {
    val isTersedia = status == "tersedia"
    val background = if (isTersedia) HijauMuda else MerahMuda
    val textColor = if (isTersedia) HijauTua else MerahTua

    Text(
        text = status.capitalizeFirst(),
        color = textColor,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .background(background, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}
