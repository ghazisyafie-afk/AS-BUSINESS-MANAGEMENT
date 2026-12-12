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
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ShoppingBag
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
import com.example.data.model.SimplePurchase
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
fun BuyScreen(
    purchases: List<SimplePurchase>,
    isSaving: Boolean,
    isFromCache: Boolean,
    hasPendingWrites: Boolean,
    operationError: String?,
    viewModel: BusinessViewModel
) {
    var date by remember { mutableStateOf(FormatUtils.todayIso()) }
    var amountStr by remember { mutableStateOf("") }
    var pendingDeletePurchase by remember { mutableStateOf<SimplePurchase?>(null) }

    val existingForDate = remember(purchases, date) {
        purchases.firstOrNull { it.date == date }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = "REKOD BELIAN",
            subtitle = "Masukkan jumlah keseluruhan pembelian barang perniagaan bagi satu tarikh."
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
                label = "TARIKH BELIAN (yyyy-MM-dd)",
                isoDate = date,
                onDateSelected = {
                    viewModel.clearOperationError()
                    date = it
                },
                testTag = "buy_date_field",
                enabled = !isSaving
            )

            Spacer(Modifier.height(12.dp))

            if (existingForDate != null) {
                NoticeCard(
                    text = "Rekod belian untuk tarikh $date sudah wujud (${FormatUtils.formatMoney(existingForDate.amount)}). Sistem membenarkan satu rekod sahaja bagi setiap tarikh — sila sunting rekod tersebut jika mahu mengubah jumlah.",
                    borderColor = AsScarlet
                )
                Spacer(Modifier.height(12.dp))
                PrimaryScarletButton(
                    text = "SUNTING REKOD $date",
                    icon = Icons.Rounded.Edit,
                    onClick = { viewModel.startEditPurchase(existingForDate) },
                    enabled = !isSaving,
                    testTag = "edit_existing_buy_button",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                BrandTextField(
                    label = "JUMLAH BELIAN HARIAN (RM)",
                    value = amountStr,
                    onValueChange = {
                        viewModel.clearOperationError()
                        amountStr = it
                    },
                    placeholder = "Contoh: 120.50 atau 120,50",
                    keyboardType = KeyboardType.Decimal,
                    testTag = "buy_amount_input",
                    enabled = !isSaving
                )
                Spacer(Modifier.height(14.dp))
                PrimaryScarletButton(
                    text = if (isSaving) "MENGESAHKAN FIREBASE..." else "SIMPAN BELIAN",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        viewModel.savePurchase(date = date, amountInput = amountStr) {
                            amountStr = ""
                        }
                    },
                    loading = isSaving,
                    testTag = "save_buy_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SectionHeader(
            title = "SENARAI BELIAN",
            subtitle = "${purchases.size} hari direkodkan"
        )

        if (purchases.isEmpty()) {
            EmptyStateCard(
                text = "Belum ada rekod belian. Jumlah semasa ialah RM 0.00.",
                icon = Icons.Rounded.ShoppingBag
            )
        } else {
            // QR Menu AS `.menu-card` list container with `.flavour-row` dividers
            BrandCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                purchases.forEachIndexed { index, purchase ->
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
                                    text = purchase.date,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AsSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = AsWhitePrimary
                                )
                                Text(
                                    text = FormatUtils.formatMalayDate(purchase.date),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AsTextSecondary
                                )
                            }
                            Text(
                                text = FormatUtils.formatMoney(purchase.amount),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AsSansFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = AsScarlet,
                                modifier = Modifier.testTag("buy_amount_${purchase.date}")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SecondaryOutlineButton(
                                text = "Edit",
                                onClick = { viewModel.startEditPurchase(purchase) },
                                enabled = !isSaving,
                                testTag = "edit_buy_${purchase.date}",
                                modifier = Modifier.weight(1f)
                            )
                            DangerPillButton(
                                text = "Padam",
                                onClick = { pendingDeletePurchase = purchase },
                                enabled = !isSaving,
                                testTag = "delete_buy_${purchase.date}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (index < purchases.lastIndex) {
                        HorizontalDivider(color = AsRowDivider)
                    }
                }
            }
        }
    }

    pendingDeletePurchase?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeletePurchase = null },
            title = { Text("Padam Rekod Belian") },
            text = {
                Text("Adakah anda pasti mahu memadam rekod belian bagi tarikh ${target.date} (${FormatUtils.formatMoney(target.amount)}) secara kekal?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePurchase(target)
                        pendingDeletePurchase = null
                    }
                ) {
                    Text("Padam", color = AsScarlet, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePurchase = null }) {
                    Text("Batal", color = AsTextSecondary)
                }
            }
        )
    }
}
