package com.example.data.model

import com.example.data.repository.BusinessRepository
import java.util.Locale

object BackupSerializer {

    fun exportCsv(snapshot: BusinessSnapshot): String {
        val dashboard = BusinessRepository.computeDashboard(snapshot)
        val rows = mutableListOf(
            listOf("Jenis", "Tarikh", "Jumlah (RM)")
        )

        val entries = buildList {
            snapshot.sales.forEach { add(Triple("Jualan", it.date, it.amount)) }
            snapshot.purchases.forEach { add(Triple("Belian", it.date, it.amount)) }
        }.sortedWith(compareByDescending<Triple<String, String, Double>> { it.second }.thenBy { it.first })

        entries.forEach { (type, date, amount) ->
            rows.add(listOf(type, date, String.format(Locale.US, "%.2f", amount)))
        }

        rows.add(listOf("Ringkasan Jumlah Jualan", "", String.format(Locale.US, "%.2f", dashboard.totalSales)))
        rows.add(listOf("Ringkasan Jumlah Belian", "", String.format(Locale.US, "%.2f", dashboard.totalPurchases)))
        rows.add(listOf("Ringkasan Untung", "", String.format(Locale.US, "%.2f", dashboard.profit)))

        val csvBody = rows.joinToString("\n") { row ->
            row.joinToString(",") { cell ->
                "\"" + cell.replace("\"", "\"\"") + "\""
            }
        }
        return "\ufeff$csvBody"
    }
}
