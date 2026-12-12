package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FormatUtils
import com.example.ui.theme.AsActiveBg
import com.example.ui.theme.AsBlackElevated
import com.example.ui.theme.AsBlackPanelDark
import com.example.ui.theme.AsBorderInput
import com.example.ui.theme.AsBorderPay
import com.example.ui.theme.AsBorderSubtle
import com.example.ui.theme.AsDangerBgTop
import com.example.ui.theme.AsDangerBorder
import com.example.ui.theme.AsDangerText
import com.example.ui.theme.AsHeroLineRed
import com.example.ui.theme.AsInputBg
import com.example.ui.theme.AsNoticeBg
import com.example.ui.theme.AsNoticeBorder
import com.example.ui.theme.AsNoticeText
import com.example.ui.theme.AsSansFontFamily
import com.example.ui.theme.AsScarlet
import com.example.ui.theme.AsSummaryBorder
import com.example.ui.theme.AsSummaryBottom
import com.example.ui.theme.AsSummaryTop
import com.example.ui.theme.AsSurfaceCard
import com.example.ui.theme.AsTagBorder
import com.example.ui.theme.AsTextLabel
import com.example.ui.theme.AsTextMuted
import com.example.ui.theme.AsTextSecondary
import com.example.ui.theme.AsWhitePrimary
import com.example.ui.theme.AsWhitePure

val MenuCardBrush = Brush.linearGradient(
    colors = listOf(AsSurfaceCard, AsBlackPanelDark)
)

val SummaryCardBrush = Brush.linearGradient(
    colors = listOf(AsSummaryTop, AsSummaryBottom)
)

/**
 * Matches QR Menu AS `.brandmark`: large, ultra-bold, tight-tracked #ED1737 "AS" mark with subtle crimson glow.
 */
@Composable
fun BrandMarkLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 36.sp,
    letterSpacing: TextUnit = (-2.6).sp
) {
    Text(
        text = "AS",
        modifier = modifier,
        style = MaterialTheme.typography.displayLarge.copy(
            fontFamily = AsSansFontFamily,
            fontSize = fontSize,
            lineHeight = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = letterSpacing,
            shadow = Shadow(
                color = AsScarlet.copy(alpha = 0.35f),
                offset = Offset.Zero,
                blurRadius = 22f
            )
        ),
        color = AsScarlet,
        maxLines = 1
    )
}

/**
 * Matches QR Menu AS `.hero-line`: horizontal gradient fading from transparent through #8D1A31.
 */
@Composable
fun HeroDividerLine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, AsHeroLineRed, Color.Transparent)
                )
            )
    )
}

@Composable
fun BrandCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AsBorderSubtle,
    contentPadding: PaddingValues = PaddingValues(17.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MenuCardBrush, shape)
            .border(1.dp, borderColor, shape)
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

@Composable
fun HeroSummaryCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AsSummaryBorder,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SummaryCardBrush, shape)
            .border(1.dp, borderColor, shape)
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    eyebrow: String? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = AsScarlet
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.1.sp
                ),
                color = AsWhitePrimary
            )
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AsTextSecondary
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    borderColor: Color = AsTagBorder,
    textColor: Color = AsScarlet
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = AsBlackElevated,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                ),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PrimaryScarletButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = tagModifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 50.dp),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AsScarlet,
            contentColor = AsWhitePure,
            disabledContainerColor = AsScarlet.copy(alpha = 0.35f),
            disabledContentColor = AsWhitePure.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.dp, if (enabled && !loading) AsScarlet else AsScarlet.copy(alpha = 0.35f)),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = AsWhitePure,
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(8.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SecondaryOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    enabled: Boolean = true,
    active: Boolean = false,
    icon: ImageVector? = null
) {
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = tagModifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) AsActiveBg else AsBlackPanelDark,
            contentColor = if (active) AsWhitePure else AsWhitePrimary,
            disabledContainerColor = AsInputBg,
            disabledContentColor = AsTextSecondary
        ),
        border = BorderStroke(1.dp, if (active) AsScarlet else AsBorderPay),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DangerPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    enabled: Boolean = true
) {
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = tagModifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AsDangerBgTop,
            contentColor = AsDangerText,
            disabledContainerColor = AsInputBg,
            disabledContentColor = AsTextSecondary
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        border = BorderStroke(1.dp, if (enabled) AsDangerBorder else AsBorderSubtle)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BrandTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                ),
                color = AsTextLabel,
                modifier = Modifier.padding(bottom = 7.dp)
            )
        }
        val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
        val isNumeric = keyboardType == KeyboardType.Decimal || keyboardType == KeyboardType.Number
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = tagMod.fillMaxWidth(),
            singleLine = singleLine,
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, color = AsTextMuted, style = MaterialTheme.typography.bodyMedium) }
            } else null,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = AsSansFontFamily,
                fontWeight = if (isNumeric) FontWeight.Bold else FontWeight.Medium,
                fontFeatureSettings = if (isNumeric) "tnum" else null,
                color = AsWhitePrimary
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AsInputBg,
                unfocusedContainerColor = AsInputBg,
                disabledContainerColor = AsInputBg,
                focusedBorderColor = AsScarlet,
                unfocusedBorderColor = AsBorderInput,
                cursorColor = AsScarlet,
                focusedTextColor = AsWhitePrimary,
                unfocusedTextColor = AsWhitePrimary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandDateField(
    label: String,
    isoDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    enabled: Boolean = true
) {
    var showPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                ),
                color = AsTextLabel,
                modifier = Modifier.padding(bottom = 7.dp)
            )
        }
        val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
        Surface(
            modifier = tagMod
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = enabled) { showPicker = true },
            shape = RoundedCornerShape(12.dp),
            color = AsInputBg,
            border = BorderStroke(1.dp, AsBorderInput)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = isoDate,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AsSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = AsWhitePrimary
                    )
                    if (FormatUtils.isValidCalendarDate(isoDate)) {
                        Text(
                            text = FormatUtils.formatMalayDate(isoDate),
                            style = MaterialTheme.typography.bodySmall,
                            color = AsTextSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Pilih tarikh",
                    tint = AsScarlet,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showPicker) {
        val initialMillis = remember(isoDate) {
            FormatUtils.parseIsoToUtcMillis(isoDate)
                ?: FormatUtils.parseIsoToUtcMillis(FormatUtils.todayIso())
                ?: System.currentTimeMillis()
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val picked = FormatUtils.utcMillisToIso(millis)
                            if (FormatUtils.isValidCalendarDate(picked)) {
                                onDateSelected(picked)
                            }
                        }
                        showPicker = false
                    }
                ) {
                    Text("Pilih", color = AsScarlet, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Batal", color = AsTextSecondary)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
fun NoticeCard(
    text: String,
    modifier: Modifier = Modifier,
    borderColor: Color = AsNoticeBorder,
    textColor: Color = AsNoticeText
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AsNoticeBg, shape)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = textColor
        )
    }
}

@Composable
fun EmptyStateCard(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, AsBorderSubtle, shape)
            .background(MenuCardBrush, shape)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AsTextSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = AsTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
