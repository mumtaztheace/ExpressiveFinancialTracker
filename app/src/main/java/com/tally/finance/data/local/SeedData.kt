package com.tally.finance.data.local

object SeedData {

    val defaultCategories: List<CategoryEntity> = listOf(
        // Expense categories (8 — matches Stitch Settings summary "8 keluar · 3 masuk")
        CategoryEntity(
            name = "Makan & Minum",
            type = "EXPENSE",
            iconKey = "restaurant",
            colorToken = "SECONDARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Belanja Harian",
            type = "EXPENSE",
            iconKey = "shopping_basket",
            colorToken = "TERTIARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Transportasi",
            type = "EXPENSE",
            iconKey = "directions_subway",
            colorToken = "TERTIARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Tempat Tinggal",
            type = "EXPENSE",
            iconKey = "home_work",
            colorToken = "PRIMARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Tagihan",
            type = "EXPENSE",
            iconKey = "bolt",
            colorToken = "PRIMARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Kopi & Camilan",
            type = "EXPENSE",
            iconKey = "local_cafe",
            colorToken = "SECONDARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Kesehatan",
            type = "EXPENSE",
            iconKey = "medical_services",
            colorToken = "PRIMARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Lainnya",
            type = "EXPENSE",
            iconKey = "shopping_bag",
            colorToken = "NEUTRAL",
            isDefault = true
        ),
        // Income categories (3 — matches Stitch Settings summary "8 keluar · 3 masuk")
        CategoryEntity(
            name = "Gaji Utama",
            type = "INCOME",
            iconKey = "payments",
            colorToken = "PRIMARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Proyek Lepas",
            type = "INCOME",
            iconKey = "work",
            colorToken = "TERTIARY",
            isDefault = true
        ),
        CategoryEntity(
            name = "Pemasukan Lain",
            type = "INCOME",
            iconKey = "savings",
            colorToken = "PRIMARY",
            isDefault = true
        )
    )

    val defaultWallets: List<WalletEntity> = listOf(
        WalletEntity(name = "Tunai", iconKey = "payments"),
        WalletEntity(name = "Bank", iconKey = "account_balance"),
        WalletEntity(name = "E-Wallet", iconKey = "account_balance_wallet")
    )
}
