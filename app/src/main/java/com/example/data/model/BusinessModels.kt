package com.example.data.model

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class AppScreen(val route: String, val label: String) {
    HOME("home", "Dashboard"),
    SALE("sale", "Jualan"),
    BUY("buy", "Belian"),
    REPORT("report", "Laporan"),
    SETTING("setting", "Tetapan")
}

enum class ReportPeriod(val key: String, val label: String) {
    DAILY("daily", "Harian"),
    WEEKLY("weekly", "Mingguan"),
    MONTHLY("monthly", "Bulanan"),
    YEARLY("yearly", "Tahunan")
}

enum class RecordType(val key: String, val label: String) {
    SALE("sale", "Jualan"),
    BUY("buy", "Belian")
}

data class SimpleSale(
    val id: String,
    val userId: String = "",
    val date: String,
    val amount: Double,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class SimplePurchase(
    val id: String,
    val userId: String = "",
    val date: String,
    val amount: Double,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class BusinessSnapshot(
    val sales: List<SimpleSale> = emptyList(),
    val purchases: List<SimplePurchase> = emptyList(),
    val isFromCache: Boolean = false,
    val hasPendingWrites: Boolean = false
)

data class DashboardSummary(
    val totalSales: Double = 0.0,
    val totalPurchases: Double = 0.0,
    val profit: Double = 0.0,
    val saleRecordCount: Int = 0,
    val purchaseRecordCount: Int = 0
)

data class ReportSummary(
    val period: ReportPeriod,
    val referenceDate: String,
    val fromDate: String,
    val toDate: String,
    val totalSales: Double,
    val totalPurchases: Double,
    val profit: Double,
    val saleCount: Int,
    val purchaseCount: Int
)

sealed interface AmountParseResult {
    data class Valid(val amount: Double) : AmountParseResult
    data class Invalid(val message: String) : AmountParseResult
}

object FormatUtils {
    private val isoRegex = Regex("^[12][0-9]{3}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$")
    private val unsignedDecimalRegex = Regex("^(\\d+([.,]\\d+)?|[.,]\\d+)$")
    private val negativeDecimalRegex = Regex("^-\\s*(\\d+([.,]\\d+)?|[.,]\\d+)$")
    private const val MAX_AMOUNT = 1_000_000_000.0

    fun parseAmountInput(raw: String): Double? {
        return (parseAndValidateAmount(raw, "rekod") as? AmountParseResult.Valid)?.amount
    }

    fun parseAndValidateAmount(raw: String, label: String): AmountParseResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return AmountParseResult.Invalid("Masukkan jumlah $label (tidak boleh kosong).")
        }
        if (negativeDecimalRegex.matches(trimmed)) {
            return AmountParseResult.Invalid("Jumlah $label tidak boleh bernilai negatif.")
        }
        if (!unsignedDecimalRegex.matches(trimmed)) {
            return AmountParseResult.Invalid(
                "Format jumlah $label tidak sah. Gunakan nombor dengan titik atau koma (contoh: 120.50 atau 120,50)."
            )
        }
        val normalized = trimmed.replace(',', '.')
        val value = normalized.toDoubleOrNull()
            ?: return AmountParseResult.Invalid(
                "Format jumlah $label tidak sah. Gunakan nombor dengan titik atau koma (contoh: 120.50 atau 120,50)."
            )
        if (!value.isFinite() || value <= 0.0) {
            return AmountParseResult.Invalid("Jumlah $label mestilah melebihi RM 0.00.")
        }
        if (value > MAX_AMOUNT) {
            return AmountParseResult.Invalid("Jumlah $label melebihi had maksimum yang dibenarkan.")
        }
        return AmountParseResult.Valid(value)
    }

    fun formatMoney(amount: Double): String {
        val safe = if (amount.isFinite()) amount else 0.0
        val normalized = if (abs(safe) < 0.005) 0.0 else safe
        return if (normalized < 0.0) {
            String.format(Locale.US, "-RM %.2f", -normalized)
        } else {
            String.format(Locale.US, "RM %.2f", normalized)
        }
    }

    fun formatDecimalInput(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        return if (abs(safe) < 0.005) "0" else {
            val formatted = String.format(Locale.US, "%.2f", safe)
            formatted.trimEnd('0').trimEnd('.')
        }
    }

    fun isValidCalendarDate(isoDate: String): Boolean {
        if (!isoRegex.matches(isoDate)) return false
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val parsed = sdf.parse(isoDate) ?: return false
            sdf.format(parsed) == isoDate
        } catch (_: Exception) {
            false
        }
    }

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun todayMalayDisplay(): String {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("ms", "MY"))
        return sdf.format(Date())
    }

    fun formatMalayDate(isoDate: String): String {
        if (!isValidCalendarDate(isoDate)) return isoDate
        return try {
            val inSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val outSdf = SimpleDateFormat("EEE, d MMM yyyy", Locale("ms", "MY"))
            val parsed = inSdf.parse(isoDate) ?: return isoDate
            outSdf.format(parsed)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun periodRange(
        period: ReportPeriod,
        referenceDateIso: String = todayIso()
    ): Pair<String, String> {
        val validRef = if (isValidCalendarDate(referenceDateIso)) referenceDateIso else todayIso()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val refDate = sdf.parse(validRef) ?: Date()
        val cal = Calendar.getInstance(Locale.US).apply {
            firstDayOfWeek = Calendar.MONDAY
            time = refDate
        }

        return when (period) {
            ReportPeriod.DAILY -> {
                val day = sdf.format(cal.time)
                day to day
            }
            ReportPeriod.WEEKLY -> {
                val daysFromMonday = when (cal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> 0
                    Calendar.TUESDAY -> 1
                    Calendar.WEDNESDAY -> 2
                    Calendar.THURSDAY -> 3
                    Calendar.FRIDAY -> 4
                    Calendar.SATURDAY -> 5
                    Calendar.SUNDAY -> 6
                    else -> 0
                }
                val mondayCal = (cal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -daysFromMonday)
                }
                val sundayCal = (mondayCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, 6)
                }
                sdf.format(mondayCal.time) to sdf.format(sundayCal.time)
            }
            ReportPeriod.MONTHLY -> {
                val fromCal = (cal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val toCal = (cal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                }
                sdf.format(fromCal.time) to sdf.format(toCal.time)
            }
            ReportPeriod.YEARLY -> {
                val fromCal = (cal.clone() as Calendar).apply {
                    set(Calendar.MONTH, Calendar.JANUARY)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val toCal = (cal.clone() as Calendar).apply {
                    set(Calendar.MONTH, Calendar.DECEMBER)
                    set(Calendar.DAY_OF_MONTH, 31)
                }
                sdf.format(fromCal.time) to sdf.format(toCal.time)
            }
        }
    }

    fun parseIsoToUtcMillis(isoDate: String): Long? {
        if (!isValidCalendarDate(isoDate)) return null
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(isoDate)?.time
        } catch (_: Exception) {
            null
        }
    }

    fun utcMillisToIso(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(millis))
    }
}
