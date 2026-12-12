package com.example

import com.example.data.model.AmountParseResult
import com.example.data.model.BackupSerializer
import com.example.data.model.BusinessSnapshot
import com.example.data.model.FormatUtils
import com.example.data.model.ReportPeriod
import com.example.data.model.SimplePurchase
import com.example.data.model.SimpleSale
import com.example.data.repository.BusinessRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessLogicTest {

    @Test
    fun dashboardAndProfitCalculations_handleProfitLossAndBreakEven() {
        val profitSnapshot = BusinessSnapshot(
            sales = listOf(
                SimpleSale(id = "2026-06-01", date = "2026-06-01", amount = 250.0),
                SimpleSale(id = "2026-06-02", date = "2026-06-02", amount = 150.5)
            ),
            purchases = listOf(
                SimplePurchase(id = "2026-06-01", date = "2026-06-01", amount = 120.25)
            )
        )

        val dash = BusinessRepository.computeDashboard(profitSnapshot)
        assertEquals(400.50, dash.totalSales, 0.001)
        assertEquals(120.25, dash.totalPurchases, 0.001)
        assertEquals(280.25, dash.profit, 0.001)
        assertEquals(2, dash.saleRecordCount)
        assertEquals(1, dash.purchaseRecordCount)

        val lossSnapshot = BusinessSnapshot(
            sales = listOf(SimpleSale(id = "2026-06-03", date = "2026-06-03", amount = 80.0)),
            purchases = listOf(SimplePurchase(id = "2026-06-03", date = "2026-06-03", amount = 130.0))
        )
        val lossDash = BusinessRepository.computeDashboard(lossSnapshot)
        assertEquals(-50.0, lossDash.profit, 0.001)

        val breakEvenSnapshot = BusinessSnapshot(
            sales = listOf(SimpleSale(id = "2026-06-04", date = "2026-06-04", amount = 100.0)),
            purchases = listOf(SimplePurchase(id = "2026-06-04", date = "2026-06-04", amount = 100.0))
        )
        assertEquals(0.0, BusinessRepository.computeDashboard(breakEvenSnapshot).profit, 0.001)
    }

    @Test
    fun emptyRecordsAndMissingDays_defaultToZeroRm() {
        val emptyDash = BusinessRepository.computeDashboard(BusinessSnapshot())
        assertEquals(0.0, emptyDash.totalSales, 0.001)
        assertEquals(0.0, emptyDash.totalPurchases, 0.001)
        assertEquals(0.0, emptyDash.profit, 0.001)
        assertEquals(0, emptyDash.saleRecordCount)
        assertEquals(0, emptyDash.purchaseRecordCount)

        val partialSnapshot = BusinessSnapshot(
            sales = listOf(SimpleSale(id = "2026-06-05", date = "2026-06-05", amount = 180.0)),
            purchases = listOf(SimplePurchase(id = "2026-06-06", date = "2026-06-06", amount = 65.0))
        )

        // Day with no records at all -> RM 0.00
        val quietDay = BusinessRepository.computeReport(partialSnapshot, ReportPeriod.DAILY, "2026-06-07")
        assertEquals(0.0, quietDay.totalSales, 0.001)
        assertEquals(0.0, quietDay.totalPurchases, 0.001)
        assertEquals(0.0, quietDay.profit, 0.001)
        assertEquals(0, quietDay.saleCount)
        assertEquals(0, quietDay.purchaseCount)

        // Day with sale only -> purchase treated as RM 0.00
        val saleOnlyDay = BusinessRepository.computeReport(partialSnapshot, ReportPeriod.DAILY, "2026-06-05")
        assertEquals(180.0, saleOnlyDay.totalSales, 0.001)
        assertEquals(0.0, saleOnlyDay.totalPurchases, 0.001)
        assertEquals(180.0, saleOnlyDay.profit, 0.001)

        // Day with purchase only -> sale treated as RM 0.00
        val buyOnlyDay = BusinessRepository.computeReport(partialSnapshot, ReportPeriod.DAILY, "2026-06-06")
        assertEquals(0.0, buyOnlyDay.totalSales, 0.001)
        assertEquals(65.0, buyOnlyDay.totalPurchases, 0.001)
        assertEquals(-65.0, buyOnlyDay.profit, 0.001)
    }

    @Test
    fun duplicateDateLookupAndSorting_detectExistingDailyRecords() {
        val snapshot = BusinessSnapshot(
            sales = listOf(
                SimpleSale(id = "2026-05-30", date = "2026-05-30", amount = 90.0),
                SimpleSale(id = "2026-06-12", date = "2026-06-12", amount = 220.0),
                SimpleSale(id = "2026-06-02", date = "2026-06-02", amount = 140.0)
            ),
            purchases = listOf(
                SimplePurchase(id = "2026-06-02", date = "2026-06-02", amount = 70.0)
            )
        )

        val existingSale = BusinessRepository.findSaleByDate(snapshot, "2026-06-02")
        assertNotNull(existingSale)
        assertEquals(140.0, existingSale?.amount ?: 0.0, 0.001)
        assertNull(BusinessRepository.findSaleByDate(snapshot, "2026-06-03"))

        val existingPurchase = BusinessRepository.findPurchaseByDate(snapshot, "2026-06-02")
        assertNotNull(existingPurchase)
        assertEquals(70.0, existingPurchase?.amount ?: 0.0, 0.001)
        assertNull(BusinessRepository.findPurchaseByDate(snapshot, "2026-06-12"))

        val orderedSales = BusinessRepository.sortedSales(snapshot)
        assertEquals(listOf("2026-06-12", "2026-06-02", "2026-05-30"), orderedSales.map { it.date })
    }

    @Test
    fun reportRangesAndBackdatedRecords_assignCorrectPeriods() {
        // Weekly boundaries (Monday to Sunday)
        assertEquals("2026-06-08" to "2026-06-14", FormatUtils.periodRange(ReportPeriod.WEEKLY, "2026-06-08")) // Mon
        assertEquals("2026-06-08" to "2026-06-14", FormatUtils.periodRange(ReportPeriod.WEEKLY, "2026-06-10")) // Wed
        assertEquals("2026-06-08" to "2026-06-14", FormatUtils.periodRange(ReportPeriod.WEEKLY, "2026-06-14")) // Sun
        assertEquals("2025-12-29" to "2026-01-04", FormatUtils.periodRange(ReportPeriod.WEEKLY, "2026-01-01")) // Cross-year

        // Monthly boundaries (including non-leap and leap Feb)
        assertEquals("2026-02-01" to "2026-02-28", FormatUtils.periodRange(ReportPeriod.MONTHLY, "2026-02-15"))
        assertEquals("2024-02-01" to "2024-02-29", FormatUtils.periodRange(ReportPeriod.MONTHLY, "2024-02-15"))

        // Yearly boundaries
        assertEquals("2026-01-01" to "2026-12-31", FormatUtils.periodRange(ReportPeriod.YEARLY, "2026-06-10"))

        val snapshot = BusinessSnapshot(
            sales = listOf(
                SimpleSale(id = "2025-12-31", date = "2025-12-31", amount = 500.0), // Previous year
                SimpleSale(id = "2026-05-10", date = "2026-05-10", amount = 300.0), // Backdated May
                SimpleSale(id = "2026-06-08", date = "2026-06-08", amount = 200.0), // Mon of week
                SimpleSale(id = "2026-06-14", date = "2026-06-14", amount = 100.0), // Sun of week
                SimpleSale(id = "2026-06-15", date = "2026-06-15", amount = 400.0)  // Next week Mon
            ),
            purchases = listOf(
                SimplePurchase(id = "2026-05-10", date = "2026-05-10", amount = 120.0),
                SimplePurchase(id = "2026-06-10", date = "2026-06-10", amount = 90.0)
            )
        )

        val weekly = BusinessRepository.computeReport(snapshot, ReportPeriod.WEEKLY, "2026-06-10")
        assertEquals(300.0, weekly.totalSales, 0.001) // 200 + 100
        assertEquals(90.0, weekly.totalPurchases, 0.001)
        assertEquals(210.0, weekly.profit, 0.001)
        assertEquals(2, weekly.saleCount)
        assertEquals(1, weekly.purchaseCount)

        val mayReport = BusinessRepository.computeReport(snapshot, ReportPeriod.MONTHLY, "2026-05-20")
        assertEquals(300.0, mayReport.totalSales, 0.001)
        assertEquals(120.0, mayReport.totalPurchases, 0.001)
        assertEquals(180.0, mayReport.profit, 0.001)

        val juneReport = BusinessRepository.computeReport(snapshot, ReportPeriod.MONTHLY, "2026-06-10")
        assertEquals(700.0, juneReport.totalSales, 0.001) // 200 + 100 + 400
        assertEquals(90.0, juneReport.totalPurchases, 0.001)
        assertEquals(610.0, juneReport.profit, 0.001)

        val yearly2026 = BusinessRepository.computeReport(snapshot, ReportPeriod.YEARLY, "2026-06-10")
        assertEquals(1000.0, yearly2026.totalSales, 0.001) // excludes 2025-12-31
        assertEquals(210.0, yearly2026.totalPurchases, 0.001)
        assertEquals(790.0, yearly2026.profit, 0.001)
    }

    @Test
    fun calendarDateValidation_rejectsInvalidDatesAndPreservesUtcRoundTrip() {
        val validDates = listOf("2026-01-31", "2024-02-29", "2000-02-29", "2026-04-30", "2026-12-31")
        validDates.forEach { date ->
            assertTrue("Expected valid calendar date: $date", FormatUtils.isValidCalendarDate(date))
            val millis = FormatUtils.parseIsoToUtcMillis(date)
            assertNotNull("Expected UTC millis for $date", millis)
            assertEquals(date, FormatUtils.utcMillisToIso(millis!!))
        }

        val invalidDates = listOf(
            "2026-02-29",
            "2026-02-30",
            "2025-02-29",
            "1900-02-29",
            "2026-04-31",
            "2026-06-31",
            "2026-09-31",
            "2026-11-31",
            "2026-13-01",
            "2026-00-10",
            "2026-05-00",
            "2026-05-32",
            "2026-5-1",
            "2026/05/01",
            ""
        )
        invalidDates.forEach { date ->
            assertFalse("Expected invalid calendar date: $date", FormatUtils.isValidCalendarDate(date))
        }
    }

    @Test
    fun moneyFormattingAndCsvExport_produceExpectedOutput() {
        assertEquals("RM 0.00", FormatUtils.formatMoney(-0.001))
        assertEquals("RM 12.50", FormatUtils.formatMoney(12.5))
        assertEquals("-RM 45.75", FormatUtils.formatMoney(-45.75))

        val snapshot = BusinessSnapshot(
            sales = listOf(SimpleSale(id = "2026-06-01", date = "2026-06-01", amount = 120.0)),
            purchases = listOf(SimplePurchase(id = "2026-06-01", date = "2026-06-01", amount = 45.5))
        )
        val csv = BackupSerializer.exportCsv(snapshot)
        assertTrue(csv.contains("\"Jualan\",\"2026-06-01\",\"120.00\""))
        assertTrue(csv.contains("\"Belian\",\"2026-06-01\",\"45.50\""))
        assertTrue(csv.contains("\"Ringkasan Untung\",\"\",\"74.50\""))
    }

    @Test
    fun amountInputParsing_acceptsDotAndCommaAndRejectsInvalidInputs() {
        val dot = FormatUtils.parseAndValidateAmount("120.50", "jualan")
        val comma = FormatUtils.parseAndValidateAmount("120,50", "jualan")
        assertTrue(dot is AmountParseResult.Valid)
        assertTrue(comma is AmountParseResult.Valid)
        assertEquals(120.50, (dot as AmountParseResult.Valid).amount, 0.0001)
        assertEquals(120.50, (comma as AmountParseResult.Valid).amount, 0.0001)
        assertEquals("RM 120.50", FormatUtils.formatMoney(comma.amount))

        assertEquals(0.50, FormatUtils.parseAmountInput(".50")!!, 0.0001)
        assertEquals(0.50, FormatUtils.parseAmountInput(",50")!!, 0.0001)
        assertEquals(350.0, FormatUtils.parseAmountInput(" 350 ")!!, 0.0001)
        assertEquals(12.5, FormatUtils.parseAmountInput("12,5")!!, 0.0001)

        // Empty input rejected
        val emptyRes = FormatUtils.parseAndValidateAmount("   ", "jualan")
        assertTrue(emptyRes is AmountParseResult.Invalid)
        assertTrue((emptyRes as AmountParseResult.Invalid).message.contains("kosong"))

        // Negative input rejected
        val negRes = FormatUtils.parseAndValidateAmount("-12,50", "belian")
        assertTrue(negRes is AmountParseResult.Invalid)
        assertTrue((negRes as AmountParseResult.Invalid).message.contains("negatif"))

        // Zero input rejected
        val zeroComma = FormatUtils.parseAndValidateAmount("0,00", "jualan")
        val zeroDot = FormatUtils.parseAndValidateAmount("0.00", "jualan")
        assertTrue(zeroComma is AmountParseResult.Invalid)
        assertTrue(zeroDot is AmountParseResult.Invalid)
        assertTrue((zeroComma as AmountParseResult.Invalid).message.contains("melebihi RM 0.00"))

        // Invalid formats rejected
        val badInputs = listOf("abc", "12,34,56", "12.34,56", "120.", "120,", ".", ",", "1e4", "120d")
        badInputs.forEach { raw ->
            val res = FormatUtils.parseAndValidateAmount(raw, "jualan")
            assertTrue("Expected invalid amount for '$raw'", res is AmountParseResult.Invalid)
            assertNull(FormatUtils.parseAmountInput(raw))
        }
    }
}
