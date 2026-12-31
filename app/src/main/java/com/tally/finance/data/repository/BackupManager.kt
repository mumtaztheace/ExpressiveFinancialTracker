package com.tally.finance.data.repository

import com.tally.finance.data.local.CategoryEntity
import com.tally.finance.data.local.TallyDatabase
import com.tally.finance.data.local.TransactionEntity
import com.tally.finance.data.local.WalletEntity
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class BackupManager(private val database: TallyDatabase) {

    suspend fun exportJson(): String {
        val categories = database.categoryDao().getAllOnce()
        val wallets = database.walletDao().getAllOnce()
        val transactions = database.transactionDao().getAllOnce()

        val root = JSONObject().apply {
            put("app", "Tally")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())

            put("categories", JSONArray().apply {
                categories.forEach { cat ->
                    put(
                        JSONObject().apply {
                            put("id", cat.id)
                            put("name", cat.name)
                            put("type", cat.type)
                            put("iconKey", cat.iconKey)
                            put("colorToken", cat.colorToken)
                            put("isDefault", cat.isDefault)
                        }
                    )
                }
            })

            put("wallets", JSONArray().apply {
                wallets.forEach { wallet ->
                    put(
                        JSONObject().apply {
                            put("id", wallet.id)
                            put("name", wallet.name)
                            put("iconKey", wallet.iconKey)
                        }
                    )
                }
            })

            put("transactions", JSONArray().apply {
                transactions.forEach { tx ->
                    put(
                        JSONObject().apply {
                            put("id", tx.id)
                            put("type", tx.type)
                            put("amount", tx.amount)
                            put("categoryId", tx.categoryId)
                            put("walletId", tx.walletId)
                            put("note", tx.note)
                            put("timestampMillis", tx.timestampMillis)
                        }
                    )
                }
            })
        }
        return root.toString(2)
    }

    suspend fun exportCsv(): String {
        val rows = database.transactionDao().getAllWithDetailsOnce()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME.withZone(ZoneId.systemDefault())
        val sb = StringBuilder()
        sb.appendLine("id,date_time,type,amount,category,wallet,note")
        rows.forEach { item ->
            val dt = formatter.format(Instant.ofEpochMilli(item.transaction.timestampMillis))
            val safeCat = csvEscape(item.category.name)
            val safeWallet = csvEscape(item.wallet.name)
            val safeNote = csvEscape(item.transaction.note)
            sb.appendLine(
                "${item.transaction.id},$dt,${item.transaction.type},${item.transaction.amount},$safeCat,$safeWallet,$safeNote"
            )
        }
        return sb.toString()
    }

    suspend fun importJson(rawJson: String): Int {
        val root = JSONObject(rawJson)
        val categoriesArr = root.optJSONArray("categories") ?: JSONArray()
        val walletsArr = root.optJSONArray("wallets") ?: JSONArray()
        val txArr = root.optJSONArray("transactions") ?: JSONArray()

        val categories = buildList {
            for (i in 0 until categoriesArr.length()) {
                val obj = categoriesArr.getJSONObject(i)
                add(
                    CategoryEntity(
                        id = obj.getLong("id"),
                        name = obj.getString("name"),
                        type = obj.getString("type"),
                        iconKey = obj.optString("iconKey", "shopping_bag"),
                        colorToken = obj.optString("colorToken", "NEUTRAL"),
                        isDefault = obj.optBoolean("isDefault", false)
                    )
                )
            }
        }

        val wallets = buildList {
            for (i in 0 until walletsArr.length()) {
                val obj = walletsArr.getJSONObject(i)
                add(
                    WalletEntity(
                        id = obj.getLong("id"),
                        name = obj.getString("name"),
                        iconKey = obj.optString("iconKey", "account_balance")
                    )
                )
            }
        }

        val transactions = buildList {
            for (i in 0 until txArr.length()) {
                val obj = txArr.getJSONObject(i)
                add(
                    TransactionEntity(
                        id = obj.getLong("id"),
                        type = obj.getString("type"),
                        amount = obj.getLong("amount"),
                        categoryId = obj.getLong("categoryId"),
                        walletId = obj.getLong("walletId"),
                        note = obj.optString("note", ""),
                        timestampMillis = obj.getLong("timestampMillis")
                    )
                )
            }
        }

        if (categories.isNotEmpty()) database.categoryDao().insertAll(categories)
        if (wallets.isNotEmpty()) database.walletDao().insertAll(wallets)
        if (transactions.isNotEmpty()) database.transactionDao().insertAll(transactions)
        database.ensureSeeded()
        return transactions.size
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
