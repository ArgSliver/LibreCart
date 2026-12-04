package com.librecart.app.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Adjust
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cabin
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildFriendly
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalConvenienceStore
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.LocalMall
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.OutdoorGrill
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.ui.graphics.vector.ImageVector

data class IconChoice(val key: String, val label: String, val icon: ImageVector)

object AppIcons {
    val listIcons: List<IconChoice> = listOf(
        IconChoice("home", "Home", Icons.Rounded.Home),
        IconChoice("directions_car", "Car / Travel", Icons.Rounded.DirectionsCar),
        IconChoice("flight", "Flight", Icons.Rounded.Flight),
        IconChoice("luggage", "Suitcase", Icons.Rounded.Luggage),
        IconChoice("shopping_cart", "Cart", Icons.Rounded.ShoppingCart),
        IconChoice("shopping_basket", "Basket", Icons.Rounded.ShoppingBasket),
        IconChoice("inventory_2", "Bulk / Pantry", Icons.Rounded.Inventory2),
        IconChoice("backpack", "Backpack", Icons.Rounded.Backpack),
        IconChoice("terrain", "Camping", Icons.Rounded.Terrain),
        IconChoice("cabin", "Cabin", Icons.Rounded.Cabin),
        IconChoice("beach_access", "Beach", Icons.Rounded.BeachAccess),
        IconChoice("outdoor_grill", "BBQ / Grill", Icons.Rounded.OutdoorGrill),
        IconChoice("celebration", "Party", Icons.Rounded.Celebration),
        IconChoice("work", "Work", Icons.Rounded.Work),
        IconChoice("fitness_center", "Fitness", Icons.Rounded.FitnessCenter),
        IconChoice("child_friendly", "Baby / Kids", Icons.Rounded.ChildFriendly),
        IconChoice("pets", "Pets", Icons.Rounded.Pets),
        IconChoice("medical_services", "Health", Icons.Rounded.MedicalServices),
        IconChoice("build", "Hardware", Icons.Rounded.Build),
        IconChoice("card_giftcard", "Gifts", Icons.Rounded.CardGiftcard),
        IconChoice("favorite", "Favorites", Icons.Rounded.Favorite),
        IconChoice("star", "Special", Icons.Rounded.Star),
        IconChoice("restaurant", "Meals", Icons.Rounded.Restaurant),
        IconChoice("local_cafe", "Coffee / Snacks", Icons.Rounded.LocalCafe)
    )

    val categoryIcons: List<IconChoice> = listOf(
        IconChoice("eco", "Produce", Icons.Rounded.Eco),
        IconChoice("egg", "Dairy & Eggs", Icons.Rounded.Egg),
        IconChoice("set_meal", "Meat & Fish", Icons.Rounded.SetMeal),
        IconChoice("bakery_dining", "Bakery", Icons.Rounded.BakeryDining),
        IconChoice("kitchen", "Pantry", Icons.Rounded.Kitchen),
        IconChoice("ac_unit", "Frozen", Icons.Rounded.AcUnit),
        IconChoice("local_cafe", "Beverages", Icons.Rounded.LocalCafe),
        IconChoice("cookie", "Snacks", Icons.Rounded.Cookie),
        IconChoice("cleaning_services", "Household", Icons.Rounded.CleaningServices),
        IconChoice("spa", "Personal Care", Icons.Rounded.Spa),
        IconChoice("pets", "Pets", Icons.Rounded.Pets),
        IconChoice("medical_services", "Health", Icons.Rounded.MedicalServices),
        IconChoice("fastfood", "Deli / Ready", Icons.Rounded.Fastfood),
        IconChoice("icecream", "Desserts", Icons.Rounded.Icecream),
        IconChoice("local_dining", "Condiments", Icons.Rounded.LocalDining),
        IconChoice("outdoor_grill", "Grill", Icons.Rounded.OutdoorGrill),
        IconChoice("child_friendly", "Baby", Icons.Rounded.ChildFriendly),
        IconChoice("yard", "Garden", Icons.Rounded.Yard),
        IconChoice("devices", "Electronics", Icons.Rounded.Devices),
        IconChoice("checkroom", "Clothing", Icons.Rounded.Checkroom),
        IconChoice("build", "Tools", Icons.Rounded.Build),
        IconChoice("category", "General", Icons.Rounded.Category)
    )

    val storeIcons: List<IconChoice> = listOf(
        IconChoice("storefront", "Storefront", Icons.Rounded.Storefront),
        IconChoice("warehouse", "Warehouse / Club", Icons.Rounded.Warehouse),
        IconChoice("shopping_bag", "Discount Market", Icons.Rounded.ShoppingBag),
        IconChoice("local_gas_station", "Gas / Convenience", Icons.Rounded.LocalGasStation),
        IconChoice("local_grocery_store", "Supermarket", Icons.Rounded.LocalGroceryStore),
        IconChoice("store", "Local Shop", Icons.Rounded.Store),
        IconChoice("adjust", "Target / Big Box", Icons.Rounded.Adjust),
        IconChoice("local_florist", "Organic / Specialty", Icons.Rounded.LocalFlorist),
        IconChoice("local_pharmacy", "Pharmacy", Icons.Rounded.LocalPharmacy),
        IconChoice("local_mall", "Mall / Retail", Icons.Rounded.LocalMall),
        IconChoice("local_convenience_store", "Corner Store", Icons.Rounded.LocalConvenienceStore),
        IconChoice("bakery_dining", "Bakery", Icons.Rounded.BakeryDining),
        IconChoice("build", "Hardware", Icons.Rounded.Build),
        IconChoice("pets", "Pet Store", Icons.Rounded.Pets)
    )

    private val allIconsMap: Map<String, ImageVector> =
        (listIcons + categoryIcons + storeIcons).associate { it.key to it.icon }

    fun resolve(key: String?, fallback: ImageVector = Icons.Rounded.Category): ImageVector =
        key?.let { allIconsMap[it] } ?: fallback

    val presetColors: List<Long> = listOf(
        0xFF2E7D32L, // Forest Green
        0xFF43A047L, // Leaf Green
        0xFF00897BL, // Teal
        0xFF00838FL, // Cyan Deep
        0xFF0288D1L, // Ocean Blue
        0xFF0071CEL, // Walmart Blue
        0xFF1565C0L, // Cobalt
        0xFF00205BL, // Navy
        0xFF3949ABL, // Indigo
        0xFF6A1B9AL, // Purple
        0xFF8839EFL, // Mauve
        0xFFAD1457L, // Berry
        0xFFC62828L, // Crimson
        0xFFE31837L, // Costco Red
        0xFFD84315L, // Deep Orange
        0xFFEF6C00L, // Amber Orange
        0xFFD97706L, // Warm Gold
        0xFF795548L, // Warm Brown
        0xFF546E7AL, // Slate
        0xFF37474FL  // Charcoal
    )
}
