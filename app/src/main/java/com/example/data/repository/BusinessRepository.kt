package com.example.data.repository

import com.example.data.model.BusinessSnapshot
import com.example.data.model.DashboardSummary
import com.example.data.model.FormatUtils
import com.example.data.model.ReportPeriod
import com.example.data.model.ReportSummary
import com.example.data.model.SimplePurchase
import com.example.data.model.SimpleSale

object BusinessRepository {

    fun computeDashboard(snapshot: BusinessSnapshot): DashboardSummary {
        val totalSales = snapshot.sales.sumOf { it.amount }
        val totalPurchases = snapshot.purchases.sumOf { it.amount }
        return DashboardSummary(
            totalSales = totalSales,
            totalPurchases = totalPurchases,
            profit = totalSales - totalPurchases,
            saleRecordCount = snapshot.sales.size,
            purchaseRecordCount = snapshot.purchases.size
        )
    }

    fun computeReport(
        snapshot: BusinessSnapshot,
        period: ReportPeriod,
        referenceDateIso: String = FormatUtils.todayIso()
    ): ReportSummary {
        val validRef = if (FormatUtils.isValidCalendarDate(referenceDateIso)) {
            referenceDateIso
        } else {
            FormatUtils.todayIso()
        }
        val (from, to) = FormatUtils.periodRange(period, validRef)

        val periodSales = snapshot.sales.filter { it.date in from..to }
        val periodPurchases = snapshot.purchases.filter { it.date in from..to }

        val totalSales = periodSales.sumOf { it.amount }
        val totalPurchases = periodPurchases.sumOf { it.amount }

        return ReportSummary(
            period = period,
            referenceDate = validRef,
            fromDate = from,
            toDate = to,
            totalSales = totalSales,
            totalPurchases = totalPurchases,
            profit = totalSales - totalPurchases,
            saleCount = periodSales.size,
            purchaseCount = periodPurchases.size
        )
    }

    fun findSaleByDate(snapshot: BusinessSnapshot, date: String): SimpleSale? =
        snapshot.sales.firstOrNull { it.date == date }

    fun findPurchaseByDate(snapshot: BusinessSnapshot, date: String): SimplePurchase? =
        snapshot.purchases.firstOrNull { it.date == date }

    fun sortedSales(snapshot: BusinessSnapshot): List<SimpleSale> =
        snapshot.sales.sortedWith(
            compareByDescending<SimpleSale> { it.date }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
        )

    fun sortedPurchases(snapshot: BusinessSnapshot): List<SimplePurchase> =
        snapshot.purchases.sortedWith(
            compareByDescending<SimplePurchase> { it.date }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
        )
}
