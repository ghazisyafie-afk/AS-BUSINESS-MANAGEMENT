package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.BrandCard
import com.example.ui.components.DangerPillButton
import com.example.ui.components.NoticeCard
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AsProfitGreen
import com.example.ui.theme.AsTextSecondary
import com.example.ui.theme.AsWhitePrimary

@Composable
fun SettingScreen(
    userEmail: String?,
    userName: String?,
    onExportCsv: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = "TETAPAN"
        )

        BrandCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AKAUN GOOGLE & FIREBASE",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = AsWhitePrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = userName?.takeIf { it.isNotBlank() } ?: "Pengguna Google",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AsWhitePrimary
                    )
                    if (!userEmail.isNullOrBlank()) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = AsTextSecondary
                        )
                    }
                }
                StatusPill(
                    text = "DISAMBUNG",
                    dotColor = AsProfitGreen,
                    textColor = AsWhitePrimary
                )
            }
            Spacer(Modifier.height(14.dp))
            DangerPillButton(
                text = "LOG KELUAR AKAUN GOOGLE",
                onClick = onSignOut,
                testTag = "sign_out_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        BrandCard {
            Text(
                text = "EKSPORT REKOD",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = AsWhitePrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Muat turun semua rekod jualan, belian dan ringkasan untung dalam format CSV.",
                style = MaterialTheme.typography.bodySmall,
                color = AsTextSecondary
            )
            Spacer(Modifier.height(12.dp))
            SecondaryOutlineButton(
                text = "EKSPORT TRANSAKSI CSV",
                icon = Icons.Rounded.FileDownload,
                onClick = onExportCsv,
                testTag = "export_csv_settings_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        NoticeCard(
            "Rekod disimpan terus ke awan Firebase di bawah koleksi bm_sales dan bm_purchases mengikut akaun Google anda. Data terdahulu tidak diubah atau dipadam."
        )
    }
}
