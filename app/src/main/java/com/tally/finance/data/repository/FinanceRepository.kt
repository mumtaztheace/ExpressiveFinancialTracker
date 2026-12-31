package com.tally.finance.data.repository

import com.tally.finance.data.local.CategoryEntity
import com.tally.finance.data.local.TallyDatabase
import com.tally.finance.data.local.TransactionEntity
import com.tally.finance.data.local.TransactionWithDetails
import com.tally.finance.data.local.WalletEntity
import com.tally.finance.domain.CategoryColorToken
import com.tally.finance.domain.TransactionType
import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val database: TallyDatabase) {

    private val categoryDao = database.categoryDao()
    private val walletDao = database.walletDao()
    private val transactionDao = database.transactionDao()

    fun observeAllTransactions(): Flow<List<TransactionWithDetails>> =
        transactionDao.observeAllWithDetails()

    fun observeTransactionsBetween(
        startMillis: Long,
        endMillisExclusive: Long
    ): Flow<List<TransactionWithDetails>> =
        transactionDao.observeBetweenWithDetails(startMillis, endMillisExclusive)

    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()

    fun observeWallets(): Flow<List<WalletEntity>> = walletDao.observeAll()

    suspend fun getTransactionById(id: Long): TransactionEntity? = transactionDao.getById(id)

    suspend fun addTransaction(
        type: TransactionType,
        amount: Long,
        categoryId: Long,
        walletId: Long,
        note: String,
        timestampMillis: Long
    ): Long {
        return transactionDao.insert(
            TransactionEntity(
                type = type.name,
                amount = amount,
                categoryId = categoryId,
                walletId = walletId,
                note = note.trim(),
                timestampMillis = timestampMillis
            )
        )
    }

    suspend fun updateTransaction(entity: TransactionEntity) {
        transactionDao.update(entity.copy(note = entity.note.trim()))
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    suspend fun deleteAllTransactions() {
        transactionDao.deleteAll()
    }

    suspend fun addCategory(
        name: String,
        type: TransactionType,
        iconKey: String,
        colorToken: CategoryColorToken
    ): Long {
        return categoryDao.insert(
            CategoryEntity(
                name = name.trim(),
                type = type.name,
                iconKey = iconKey,
                colorToken = colorToken.name,
                isDefault = false
            )
        )
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.update(category.copy(name = category.name.trim()))
    }

    /**
     * Returns true if deleted, false if the category is still used by transactions or is the last of its type.
     */
    suspend fun tryDeleteCategory(category: CategoryEntity): Boolean {
        val sameTypeCount = categoryDao.getAllOnce().count { it.type == category.type }
        if (sameTypeCount <= 1) return false
        val inUseCount = categoryDao.countTransactionsUsing(category.id)
        if (inUseCount > 0) return false
        categoryDao.delete(category)
        return true
    }

    suspend fun ensureSeeded() {
        database.ensureSeeded()
    }
}
