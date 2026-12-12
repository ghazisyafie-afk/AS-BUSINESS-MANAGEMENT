package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppScreen
import com.example.data.model.DashboardSummary
import com.example.data.model.FormatUtils
import com.example.ui.components.BrandCard
import com.example.ui.components.HeroSummaryCard
import com.example.ui.components.NoticeCard
import com.example.ui.components.PrimaryScarletButton
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AsProfitGreen
import com.example.ui.theme.AsSansFontFamily
import com.example.ui.theme.AsScarlet
import com.example.ui.theme.AsSummaryDivider
import com.example.ui.theme.AsTextLabel
import com.example.ui.theme.AsTextSecondary
import com.example.ui.theme.AsWhitePrimary
import com.example.ui.theme.AsWhitePure

@Composable
fun HomeScreen(
    summary: DashboardSummary,
    isFromCache: Boolean = false,
    hasPendingWrites: Boolean = false,
    onNavigate: (AppScreen) -> Unit
) {
    val profitColor = if (summary.profit >= 0.0) AsProfitGreen else AsScarlet
    val pillText = when {
        hasPendingWrites -> "BELUM DISAHKAN"
        isFromCache -> "LUAR TALIAN"
        else -> "DISAHKAN"
    }
    val pillColor = if (hasPendingWrites || isFromCache) AsScarlet else AsProfitGreen

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = "RINGKASAN PERNIAGAAN",
            subtitle = FormatUtils.todayMalayDisplay(),
            trailing = {
                StatusPill(
                    text = pillText,
                    dotColor = pillColor,
                    textColor = if (hasPendingWrites || isFromCache) AsScarlet else AsWhitePrimary
                )
            }
        )

        if (hasPendingWrites || isFromCache) {
            NoticeCard(
                text = "Sambungan pelayan Firebase belum disahkan (paparan cache tempatan). Sambungan internet diperlukan sebelum sebarang simpanan, suntingan atau pemadaman disahkan.",
                borderColor = AsScarlet,
                textColor = AsWhitePrimary
            )
        }

        // QR Menu AS .summary-card style Hero Profit Card
        HeroSummaryCard(contentPadding = PaddingValues(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UNTUNG KESELURUHAN",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = AsWhitePrimary
                )
                StatusPill(
                    text = "LIVE TOTAL",
                    textColor = AsScarlet
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = FormatUtils.formatMoney(summary.profit),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = AsSansFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 36.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = profitColor,
                modifier = Modifier.testTag("dashboard_hero_profit")
            )

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = AsSummaryDivider)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Formula: Jumlah Jualan - Jumlah Belian",
                    style = MaterialTheme.typography.bodySmall,
                    color = AsTextLabel,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = AsScarlet,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Total Sales & Total Purchases Tiles matching .menu-card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryTile(
                label = "JUMLAH JUALAN",
                amount = FormatUtils.formatMoney(summary.totalSales),
                caption = "${summary.saleRecordCount} rekod hari",
                accentColor = AsWhitePure,
                testTag = "dashboard_total_sales",
                modifier = Modifier.weight(1f)
            )
            SummaryTile(
                label = "JUMLAH BELIAN",
                amount = FormatUtils.formatMoney(summary.totalPurchases),
                caption = "${summary.purchaseRecordCount} rekod hari",
                accentColor = AsScarlet,
                testTag = "dashboard_total_purchases",
                modifier = Modifier.weight(1f)
            )
        }

        // Quick Actions Card matching .form-card
        BrandCard {
            Text(
                text = "TINDAKAN PANTAS",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                ),
                color = AsWhitePrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Pilih tindakan untuk merekod atau menyemak laporan harian.",
                style = MaterialTheme.typography.bodySmall,
                color = AsTextSecondary
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryScarletButton(
                    text = "REKOD JUALAN",
                    icon = Icons.Rounded.Add,
                    onClick = { onNavigate(AppScreen.SALE) },
                    testTag = "quick_sale",
                    modifier = Modifier.weight(1f)
                )
                SecondaryOutlineButton(
                    text = "REKOD BELIAN",
                    icon = Icons.Rounded.ShoppingBag,
                    onClick = { onNavigate(AppScreen.BUY) },
                    testTag = "quick_buy",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            SecondaryOutlineButton(
                text = "BUKA LAPORAN (HARIAN · MINGGUAN · BULANAN · TAHUNAN)",
                icon = Icons.Rounded.Assessment,
                onClick = { onNavigate(AppScreen.REPORT) },
                testTag = "quick_report",
                modifier = Modifier.fillMaxWidth()
            )
        }

        NoticeCard(
            "Satu rekod jualan dan satu rekod belian sahaja dibenarkan bagi setiap tarikh. Tarikh tanpa rekod dianggap RM 0.00 dalam pengiraan laporan."
        )
    }
}

@Composable
private fun SummaryTile(
    label: String,
    amount: String,
    caption: String,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    BrandCard(
        modifier = modifier,
        contentPadding = PaddingValues(15.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            ),
            color = AsTextLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = AsSansFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                fontFeatureSettings = "tnum"
            ),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag(testTag)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = AsTextSecondary
        )
    }
}
