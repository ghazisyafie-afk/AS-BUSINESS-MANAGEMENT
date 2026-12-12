package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FormatUtils
import com.example.ui.theme.AsBorderSubtle
import com.example.ui.theme.AsLossRed
import com.example.ui.theme.AsScarletBright
import com.example.ui.theme.AsWhitePrimary
import com.example.ui.viewmodel.BusinessViewModel
import com.example.ui.viewmodel.EditTarget

@Composable
fun EditRecordDialog(
    target: EditTarget,
    isSaving: Boolean,
    operationError: String?,
    viewModel: BusinessViewModel
) {
    Dialog(
        onDismissRequest = { if (!isSaving) viewModel.dismissEdit() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val shape = RoundedCornerShape(20.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 580.dp)
                .clip(shape)
                .background(MenuCardBrush, shape)
                .border(1.dp, AsBorderSubtle, shape)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (target) {
                    is EditTarget.SaleEdit -> {
                        val sale = target.sale
                        var date by remember(sale.id) { mutableStateOf(sale.date) }
                        var amountStr by remember(sale.id) {
                            mutableStateOf(FormatUtils.formatDecimalInput(sale.amount))
                        }

                        SectionHeader(
                            title = "Sunting Rekod Jualan",
                            subtitle = "Tarikh asal: ${sale.date}"
                        )

                        BrandDateField(
                            label = "Tarikh Jualan (yyyy-MM-dd)",
                            isoDate = date,
                            onDateSelected = {
                                viewModel.clearOperationError()
                                date = it
                            },
                            testTag = "edit_sale_date",
                            enabled = !isSaving
                        )

                        BrandTextField(
                            label = "Jumlah Jualan Harian (RM)",
                            value = amountStr,
                            onValueChange = {
                                viewModel.clearOperationError()
                                amountStr = it
                            },
                            placeholder = "Contoh: 120.50 atau 120,50",
                            keyboardType = KeyboardType.Decimal,
                            testTag = "edit_sale_amount",
                            enabled = !isSaving
                        )

                        if (date != sale.date) {
                            NoticeCard(
                                text = "Mengubah tarikh akan memindahkan rekod ini ke $date jika tarikh tersebut belum mempunyai rekod.",
                                borderColor = AsScarletBright
                            )
                        }

                        if (operationError != null) {
                            NoticeCard(
                                text = operationError,
                                borderColor = AsLossRed,
                                textColor = AsWhitePrimary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SecondaryOutlineButton(
                                text = "Batal",
                                onClick = { viewModel.dismissEdit() },
                                enabled = !isSaving,
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryScarletButton(
                                text = if (isSaving) "Mengesahkan..." else "Simpan",
                                onClick = {
                                    viewModel.commitSaleEdit(
                                        original = sale,
                                        newDate = date,
                                        newAmountInput = amountStr
                                    )
                                },
                                loading = isSaving,
                                testTag = "confirm_edit_sale_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is EditTarget.BuyEdit -> {
                        val purchase = target.purchase
                        var date by remember(purchase.id) { mutableStateOf(purchase.date) }
                        var amountStr by remember(purchase.id) {
                            mutableStateOf(FormatUtils.formatDecimalInput(purchase.amount))
                        }

                        SectionHeader(
                            title = "Sunting Rekod Belian",
                            subtitle = "Tarikh asal: ${purchase.date}"
                        )

                        BrandDateField(
                            label = "Tarikh Belian (yyyy-MM-dd)",
                            isoDate = date,
                            onDateSelected = {
                                viewModel.clearOperationError()
                                date = it
                            },
                            testTag = "edit_buy_date",
                            enabled = !isSaving
                        )

                        BrandTextField(
                            label = "Jumlah Belian Harian (RM)",
                            value = amountStr,
                            onValueChange = {
                                viewModel.clearOperationError()
                                amountStr = it
                            },
                            placeholder = "Contoh: 120.50 atau 120,50",
                            keyboardType = KeyboardType.Decimal,
                            testTag = "edit_buy_amount",
                            enabled = !isSaving
                        )

                        if (date != purchase.date) {
                            NoticeCard(
                                text = "Mengubah tarikh akan memindahkan rekod ini ke $date jika tarikh tersebut belum mempunyai rekod.",
                                borderColor = AsScarletBright
                            )
                        }

                        if (operationError != null) {
                            NoticeCard(
                                text = operationError,
                                borderColor = AsLossRed,
                                textColor = AsWhitePrimary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SecondaryOutlineButton(
                                text = "Batal",
                                onClick = { viewModel.dismissEdit() },
                                enabled = !isSaving,
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryScarletButton(
                                text = if (isSaving) "Mengesahkan..." else "Simpan",
                                onClick = {
                                    viewModel.commitPurchaseEdit(
                                        original = purchase,
                                        newDate = date,
                                        newAmountInput = amountStr
                                    )
                                },
                                loading = isSaving,
                                testTag = "confirm_edit_buy_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
