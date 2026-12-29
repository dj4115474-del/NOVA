package com.nova.money.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val currency: String = "NGN",
    val openingBalance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class FinanceTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val currency: String,
    val type: String, // INCOME or EXPENSE
    val category: String,
    val accountId: Long = 0,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val limitAmount: Double,
    val currency: String = "NGN",
    val monthKey: String
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val currency: String = "NGN",
    val targetDate: String = ""
)

@Dao
interface FinanceDao {
    @Query("SELECT * FROM accounts ORDER BY createdAt DESC")
    fun accounts(): Flow<List<Account>>

    @Insert
    suspend fun addAccount(account: Account): Long

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun transactions(): Flow<List<FinanceTransaction>>

    @Insert
    suspend fun addTransaction(item: FinanceTransaction)

    @Delete
    suspend fun deleteTransaction(item: FinanceTransaction)

    @Query("SELECT * FROM budgets ORDER BY category")
    fun budgets(): Flow<List<Budget>>

    @Insert
    suspend fun addBudget(item: Budget)

    @Delete
    suspend fun deleteBudget(item: Budget)

    @Query("SELECT * FROM savings_goals ORDER BY id DESC")
    fun goals(): Flow<List<SavingsGoal>>

    @Insert
    suspend fun addGoal(item: SavingsGoal)

    @Query("UPDATE savings_goals SET savedAmount = savedAmount + :amount WHERE id = :goalId")
    suspend fun contribute(goalId: Long, amount: Double)

    @Delete
    suspend fun deleteGoal(item: SavingsGoal)
}

@Database(
    entities = [Account::class, FinanceTransaction::class, Budget::class, SavingsGoal::class],
    version = 1,
    exportSchema = false
)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile private var INSTANCE: FinanceDatabase? = null
        fun get(context: Context): FinanceDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FinanceDatabase::class.java,
                    "nova_finance.db"
                ).build().also { INSTANCE = it }
            }
    }
}
