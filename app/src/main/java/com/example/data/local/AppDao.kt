package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Products
    @Query("SELECT * FROM products")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products")
    suspend fun getProductsOnce(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: String)

    // Sales
    @Query("SELECT * FROM sales")
    fun observeSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales")
    suspend fun getSalesOnce(): List<SaleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSale(sale: SaleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSales(sales: List<SaleEntity>)

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun deleteSaleById(id: String)

    // Purchases
    @Query("SELECT * FROM purchases")
    fun observePurchases(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases")
    suspend fun getPurchasesOnce(): List<PurchaseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPurchase(purchase: PurchaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPurchases(purchases: List<PurchaseEntity>)

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deletePurchaseById(id: String)

    // Expenses
    @Query("SELECT * FROM expenses")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses")
    suspend fun getExpensesOnce(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: String)

    // Income
    @Query("SELECT * FROM income")
    fun observeIncome(): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM income")
    suspend fun getIncomeOnce(): List<IncomeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncome(income: IncomeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncomes(incomes: List<IncomeEntity>)

    @Query("DELETE FROM income WHERE id = :id")
    suspend fun deleteIncomeById(id: String)

    // Daily Costs
    @Query("SELECT * FROM daily_costs")
    fun observeDailyCosts(): Flow<List<DailyCostEntity>>

    @Query("SELECT * FROM daily_costs")
    suspend fun getDailyCostsOnce(): List<DailyCostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCost(dailyCost: DailyCostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCosts(dailyCosts: List<DailyCostEntity>)

    @Query("DELETE FROM daily_costs WHERE id = :id")
    suspend fun deleteDailyCostById(id: String)

    // Settings
    @Query("SELECT * FROM settings WHERE id = 1")
    fun observeSettings(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1")
    suspend fun getSettingsOnce(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: SettingsEntity)

    // Clear all for restore
    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("DELETE FROM sales")
    suspend fun clearSales()

    @Query("DELETE FROM purchases")
    suspend fun clearPurchases()

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    @Query("DELETE FROM income")
    suspend fun clearIncome()

    @Query("DELETE FROM daily_costs")
    suspend fun clearDailyCosts()

    @Transaction
    suspend fun replaceAll(
        products: List<ProductEntity>,
        sales: List<SaleEntity>,
        purchases: List<PurchaseEntity>,
        expenses: List<ExpenseEntity>,
        incomes: List<IncomeEntity>,
        dailyCosts: List<DailyCostEntity>,
        settings: SettingsEntity
    ) {
        clearProducts()
        clearSales()
        clearPurchases()
        clearExpenses()
        clearIncome()
        clearDailyCosts()
        upsertProducts(products)
        upsertSales(sales)
        upsertPurchases(purchases)
        upsertExpenses(expenses)
        upsertIncomes(incomes)
        upsertDailyCosts(dailyCosts)
        upsertSettings(settings)
    }
}
