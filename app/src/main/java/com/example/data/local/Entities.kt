package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val price: Double,
    val mode: String,
    val unitCost: Double,
    val active: Boolean,
    val deleted: Boolean
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey val id: String,
    val date: String,
    val total: Double,
    val cash: Double,
    val online: Double,
    val itemsJson: String,
    val status: String
)

@Entity(tableName = "purchases")
data class PurchaseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val date: String,
    val total: Double,
    val allocJson: String,
    val method: String,
    val status: String
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val date: String,
    val amount: Double,
    val pid: String,
    val method: String,
    val status: String
)

@Entity(tableName = "income")
data class IncomeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val date: String,
    val amount: Double,
    val method: String,
    val status: String
)

@Entity(tableName = "daily_costs")
data class DailyCostEntity(
    @PrimaryKey val id: String,
    val pid: String,
    val date: String,
    val amount: Double,
    val status: String
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val openingCash: Double = 0.0,
    val openingOnline: Double = 0.0,
    val startDate: String = "2026-12-01",
    val initialized: Boolean = false
)
