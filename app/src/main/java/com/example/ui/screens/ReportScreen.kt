package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FormatUtils
import com.example.data.model.ReportPeriod
import com.example.data.model.ReportSummary
import com.example.ui.components.BrandCard
import com.example.ui.components.BrandDateField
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
fun ReportScreen(
    summary: ReportSummary,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onSelectReferenceDate: (String) -> Unit,
    onExportCsv: () -> Unit
) {
    val periodSubtitle = when (summary.period) {
        ReportPeriod.DAILY -> "Harian · ${summary.fromDate}"
        ReportPeriod.WEEKLY -> "Mingguan (Isnin – Ahad) · ${summary.fromDate} hingga ${summary.toDate}"
        ReportPeriod.MONTHLY -> "Bulanan · ${summary.fromDate} hingga ${summary.toDate}"
        ReportPeriod.YEARLY -> "Tahunan · ${summary.fromDate} hingga ${summary.toDate}"
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = "LAPORAN",
            subtitle = periodSubtitle
        )

        // 2x2 QR Menu AS `.pay` / `.pay.active` Period Grid (ergonomic on Galaxy S24)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportPeriod.entries.chunked(2).forEach { rowPeriods ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    rowPeriods.forEach { period ->
                        val active = summary.period == period
                        SecondaryOutlineButton(
                            text = period.label.uppercase(),
                            onClick = { onSelectPeriod(period) },
                            active = active,
                            testTag = "report_period_${period.key}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Reference Date selector
        BrandCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                BrandDateField(
                    label = "TARIKH RUJUKAN TEMPOH",
                    isoDate = summary.referenceDate,
                    onDateSelected = onSelectReferenceDate,
                    testTag = "report_reference_date",
                    modifier = Modifier.weight(1f)
                )
                SecondaryOutlineButton(
                    text = "HARI INI",
                    onClick = { onSelectReferenceDate(FormatUtils.todayIso()) },
                    testTag = "report_today_button"
                )
            }
        }

        // Sales & Purchases cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReportMetricCard(
                label = "JUMLAH JUALAN",
                value = FormatUtils.formatMoney(summary.totalSales),
                caption = "${summary.saleCount} rekod jualan",
                valueColor = AsWhitePure,
                modifier = Modifier.weight(1f)
            )
            ReportMetricCard(
                label = "JUMLAH BELIAN",
                value = FormatUtils.formatMoney(summary.totalPurchases),
                caption = "${summary.purchaseCount} rekod belian",
                valueColor = AsScarlet,
                modifier = Modifier.weight(1f)
            )
        }

        // Hero Profit Card matching `.summary-card`
        HeroSummaryCard(contentPadding = PaddingValues(17.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UNTUNG (JUALAN - BELIAN)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    ),
                    color = AsWhitePrimary
                )
                StatusPill(text = summary.period.label.uppercase())
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = AsSummaryDivider)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tempoh\n${summary.fromDate} – ${summary.toDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AsTextLabel,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = FormatUtils.formatMoney(summary.profit),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AsSansFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (summary.profit >= 0.0) AsProfitGreen else AsScarlet
                )
            }
        }

        NoticeCard(
            "Laporan mengira rekod berdasarkan tarikh transaksi sebenar (yyyy-MM-dd). Tarikh yang tiada rekod dianggap RM 0.00."
        )

        PrimaryScarletButton(
            text = "EKSPORT LAPORAN CSV",
            icon = Icons.Rounded.FileDownload,
            onClick = onExportCsv,
            testTag = "export_csv_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ReportMetricCard(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    valueColor: Color = AsWhitePrimary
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
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = AsSansFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = AsTextSecondary
        )
    }
}
