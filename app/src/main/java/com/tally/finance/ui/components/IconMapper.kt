package com.tally.finance.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsSubway
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.tally.finance.domain.CategoryColorToken

object IconMapper {
    val availableKeys: List<String> = listOf(
        "restaurant",
        "local_cafe",
        "shopping_basket",
        "shopping_bag",
        "directions_subway",
        "home_work",
        "bolt",
        "medical_services",
        "payments",
        "work",
        "savings",
        "account_balance",
        "account_balance_wallet",
        "category"
    )

    fun iconFor(key: String): ImageVector = when (key) {
        "restaurant" -> Icons.Outlined.Restaurant
        "local_cafe" -> Icons.Outlined.LocalCafe
        "shopping_basket" -> Icons.Outlined.ShoppingBasket
        "shopping_bag" -> Icons.Outlined.ShoppingBag
        "directions_subway" -> Icons.Outlined.DirectionsSubway
        "home_work" -> Icons.Outlined.HomeWork
        "bolt" -> Icons.Outlined.Bolt
        "medical_services" -> Icons.Outlined.MedicalServices
        "payments" -> Icons.Outlined.Payments
        "work" -> Icons.Outlined.Work
        "savings" -> Icons.Outlined.Savings
        "account_balance" -> Icons.Outlined.AccountBalance
        "account_balance_wallet" -> Icons.Outlined.AccountBalanceWallet
        else -> Icons.Outlined.Category
    }

    fun parseColorToken(raw: String): CategoryColorToken =
        runCatching { CategoryColorToken.valueOf(raw) }.getOrDefault(CategoryColorToken.NEUTRAL)

    @Composable
    fun containerColors(token: CategoryColorToken): Pair<Color, Color> {
        val scheme = MaterialTheme.colorScheme
        return when (token) {
            CategoryColorToken.PRIMARY -> scheme.primaryContainer to scheme.onPrimaryContainer
            CategoryColorToken.SECONDARY -> scheme.secondaryContainer to scheme.onSecondaryContainer
            CategoryColorToken.TERTIARY -> scheme.tertiaryContainer to scheme.onTertiaryContainer
            CategoryColorToken.NEUTRAL -> scheme.surfaceContainerHighest to scheme.onSurface
        }
    }

    @Composable
    fun barColor(token: CategoryColorToken): Color {
        val scheme = MaterialTheme.colorScheme
        return when (token) {
            CategoryColorToken.PRIMARY -> scheme.primary
            CategoryColorToken.SECONDARY -> scheme.secondary
            CategoryColorToken.TERTIARY -> scheme.tertiary
            CategoryColorToken.NEUTRAL -> scheme.outline
        }
    }
}
