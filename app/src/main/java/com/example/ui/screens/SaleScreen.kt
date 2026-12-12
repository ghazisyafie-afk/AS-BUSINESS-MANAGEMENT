package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FormatUtils
import com.example.data.model.SimpleSale
import com.example.ui.components.BrandCard
import com.example.ui.components.BrandDateField
import com.example.ui.components.BrandTextField
import com.example.ui.components.DangerPillButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NoticeCard
import com.example.ui.components.PrimaryScarletButton
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AsRowDivider
import com.example.ui.theme.AsSansFontFamily
import com.example.ui.theme.AsScarlet
import com.example.ui.theme.AsTextSecondary
import com.example.ui.theme.AsWhitePrimary
import com.example.ui.viewmodel.BusinessViewModel

@Composable
fun SaleScreen(
    sales: List<SimpleSale>,
    isSaving: Boolean,
    isFromCache: Boolean,
    hasPendingWrites: Boolean,
    operationError: String?,
    viewModel: BusinessViewModel
) {
    var date by remember { mutableStateOf(FormatUtils.todayIso()) }
    var amountStr by remember { mutableStateOf("") }
    var pendingDeleteSale by remember { mutableStateOf<SimpleSale?>(null) }

    val existingForDate = remember(sales, date) {
        sales.firstOrNull { it.date == date }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = "REKOD JUALAN",
            subtitle = "Masukkan jumlah keseluruhan jualan harian (tunai & QR Touch 'n Go)."
        )

        if (isFromCache || hasPendingWrites) {
            NoticeCard(
                text = "Tiada pengesahan langsung dari pelayan Firebase buat masa ini. Operasi simpan, sunting dan padam memerlukan sambungan internet aktif.",
                borderColor = AsScarlet,
                textColor = AsWhitePrimary
            )
        }

        if (operationError != null) {
            NoticeCard(
                text = operationError,
                borderColor = AsScarlet,
                textColor = AsWhitePrimary
            )
        }

        BrandCard {
            BrandDateField(
                label = "TARIKH JUALAN (yyyy-MM-dd)",
                isoDate = date,
                onDateSelected = {
                    viewModel.clearOperationError()
                    date = it
                },
                testTag = "sale_date_field",
                enabled = !isSaving
            )

            Spacer(Modifier.height(12.dp))

            if (existingForDate != null) {
                NoticeCard(
                    text = "Rekod jualan untuk tarikh $date sudah wujud (${FormatUtils.formatMoney(existingForDate.amount)}). Sistem membenarkan satu rekod sahaja bagi setiap tarikh — sila sunting rekod tersebut jika mahu mengubah jumlah.",
                    borderColor = AsScarlet
                )
                Spacer(Modifier.height(12.dp))
                PrimaryScarletButton(
                    text = "SUNTING REKOD $date",
                    icon = Icons.Rounded.Edit,
                    onClick = { viewModel.startEditSale(existingForDate) },
                    enabled = !isSaving,
                    testTag = "edit_existing_sale_button",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                BrandTextField(
                    label = "JUMLAH JUALAN HARIAN (RM)",
                    value = amountStr,
                    onValueChange = {
                        viewModel.clearOperationError()
                        amountStr = it
                    },
                    placeholder = "Contoh: 250.00 atau 250,00",
                    keyboardType = KeyboardType.Decimal,
                    testTag = "sale_amount_input",
                    enabled = !isSaving
                )
                Spacer(Modifier.height(14.dp))
                PrimaryScarletButton(
                    text = if (isSaving) "MENGESAHKAN FIREBASE..." else "SIMPAN JUALAN",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        viewModel.saveSale(date = date, amountInput = amountStr) {
                            amountStr = ""
                        }
                    },
                    loading = isSaving,
                    testTag = "save_sale_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SectionHeader(
            title = "SENARAI JUALAN",
            subtitle = "${sales.size} hari direkodkan"
        )

        if (sales.isEmpty()) {
            EmptyStateCard(
                text = "Belum ada rekod jualan. Jumlah semasa ialah RM 0.00.",
                icon = Icons.Rounded.PointOfSale
            )
        } else {
            // QR Menu AS `.menu-card` list container with `.flavour-row` dividers
            BrandCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                sales.forEachIndexed { index, sale ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sale.date,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AsSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = AsWhitePrimary
                                )
                                Text(
                                    text = FormatUtils.formatMalayDate(sale.date),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AsTextSecondary
                                )
                            }
                            Text(
                                text = FormatUtils.formatMoney(sale.amount),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AsSansFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = AsScarlet,
                                modifier = Modifier.testTag("sale_amount_${sale.date}")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SecondaryOutlineButton(
                                text = "Edit",
                                onClick = { viewModel.startEditSale(sale) },
                                enabled = !isSaving,
                                testTag = "edit_sale_${sale.date}",
                                modifier = Modifier.weight(1f)
                            )
                            DangerPillButton(
                                text = "Padam",
                                onClick = { pendingDeleteSale = sale },
                                enabled = !isSaving,
                                testTag = "delete_sale_${sale.date}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (index < sales.lastIndex) {
                        HorizontalDivider(color = AsRowDivider)
                    }
                }
            }
        }
    }

    pendingDeleteSale?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSale = null },
            title = { Text("Padam Rekod Jualan") },
            text = {
                Text("Adakah anda pasti mahu memadam rekod jualan bagi tarikh ${target.date} (${FormatUtils.formatMoney(target.amount)}) secara kekal?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSale(target)
                        pendingDeleteSale = null
                    }
                ) {
                    Text("Padam", color = AsScarlet, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSale = null }) {
                    Text("Batal", color = AsTextSecondary)
                }
            }
        )
    }
}
