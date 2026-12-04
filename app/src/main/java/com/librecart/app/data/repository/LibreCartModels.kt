package com.librecart.app.data.repository

import com.librecart.app.data.db.CartItemEntity
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.ItemSortOption

data class EnrichedGroceryItem(
    val item: GroceryItemEntity,
    val list: GroceryListEntity?,
    val category: CategoryEntity?,
    val store: StoreEntity?,
    val cartEntry: CartItemEntity?
) {
    val isInCart: Boolean get() = cartEntry != null
}

data class EnrichedCartItem(
    val cart: CartItemEntity,
    val item: GroceryItemEntity,
    val list: GroceryListEntity?,
    val category: CategoryEntity?,
    val effectiveStore: StoreEntity?
)

data class StoreStopSummary(
    val store: StoreEntity?, // null = "Any / Unassigned Store"
    val totalCount: Int,
    val remainingCount: Int,
    val checkedCount: Int
) {
    val storeIdKey: Long get() = store?.id ?: UNASSIGNED_STORE_KEY
    val displayName: String get() = store?.name ?: "Any Store"

    companion object {
        const val ALL_STORES_KEY = -1L
        const val UNASSIGNED_STORE_KEY = -2L
    }
}

data class ItemSection(
    val title: String,
    val category: CategoryEntity? = null,
    val store: StoreEntity? = null,
    val list: GroceryListEntity? = null,
    val items: List<EnrichedGroceryItem>
)

object AllItemsSorter {
    fun sortAndSection(
        items: List<EnrichedGroceryItem>,
        sort: ItemSortOption
    ): List<ItemSection> {
        if (items.isEmpty()) return emptyList()
        return when (sort) {
            ItemSortOption.A_Z -> listOf(
                ItemSection(
                    title = "All Items (A → Z)",
                    items = items.sortedBy { it.item.name.lowercase() }
                )
            )
            ItemSortOption.Z_A -> listOf(
                ItemSection(
                    title = "All Items (Z → A)",
                    items = items.sortedByDescending { it.item.name.lowercase() }
                )
            )
            ItemSortOption.NEWEST -> listOf(
                ItemSection(
                    title = "Newest First",
                    items = items.sortedByDescending { it.item.createdAt }
                )
            )
            ItemSortOption.OLDEST -> listOf(
                ItemSection(
                    title = "Oldest First",
                    items = items.sortedBy { it.item.createdAt }
                )
            )
            ItemSortOption.BY_LIST -> {
                items.groupBy { it.list }
                    .entries
                    .sortedWith(compareBy<Map.Entry<GroceryListEntity?, List<EnrichedGroceryItem>>>(
                        { it.key == null },
                        { it.key?.sortOrder ?: Int.MAX_VALUE },
                        { it.key?.name?.lowercase() ?: "zzz" }
                    ))
                    .map { (list, group) ->
                        ItemSection(
                            title = list?.name ?: "No List",
                            list = list,
                            items = group.sortedBy { it.item.name.lowercase() }
                        )
                    }
            }
            ItemSortOption.BY_CATEGORY -> {
                items.groupBy { it.category }
                    .entries
                    .sortedWith(compareBy<Map.Entry<CategoryEntity?, List<EnrichedGroceryItem>>>(
                        { it.key == null },
                        { it.key?.sortOrder ?: Int.MAX_VALUE },
                        { it.key?.name?.lowercase() ?: "zzz" }
                    ))
                    .map { (cat, group) ->
                        ItemSection(
                            title = cat?.name ?: "Uncategorized",
                            category = cat,
                            items = group.sortedBy { it.item.name.lowercase() }
                        )
                    }
            }
            ItemSortOption.BY_STORE -> {
                items.groupBy { it.store }
                    .entries
                    .sortedWith(compareBy<Map.Entry<StoreEntity?, List<EnrichedGroceryItem>>>(
                        { it.key == null },
                        { it.key?.sortOrder ?: Int.MAX_VALUE },
                        { it.key?.name?.lowercase() ?: "zzz" }
                    ))
                    .map { (store, group) ->
                        ItemSection(
                            title = store?.name ?: "Any Store",
                            store = store,
                            items = group.sortedBy { it.item.name.lowercase() }
                        )
                    }
            }
        }
    }
}

object GroceryRunAnalyzer {
    /**
     * Automatically detects which stores the user needs to visit for the current Grocery Run,
     * computing total, remaining, and checked counts per store.
     */
    fun summarizeStores(cartItems: List<EnrichedCartItem>): List<StoreStopSummary> {
        if (cartItems.isEmpty()) return emptyList()
        return cartItems.groupBy { it.effectiveStore }
            .entries
            .sortedWith(compareBy<Map.Entry<StoreEntity?, List<EnrichedCartItem>>>(
                { it.key == null }, // Named stores first, "Any Store" last
                { it.key?.sortOrder ?: Int.MAX_VALUE },
                { it.key?.name?.lowercase() ?: "zzz" }
            ))
            .map { (store, group) ->
                val checked = group.count { it.cart.isChecked }
                StoreStopSummary(
                    store = store,
                    totalCount = group.size,
                    remainingCount = group.size - checked,
                    checkedCount = checked
                )
            }
    }

    fun filterByStoreKey(
        cartItems: List<EnrichedCartItem>,
        selectedStoreKey: Long
    ): List<EnrichedCartItem> = when (selectedStoreKey) {
        StoreStopSummary.ALL_STORES_KEY -> cartItems
        StoreStopSummary.UNASSIGNED_STORE_KEY -> cartItems.filter { it.effectiveStore == null }
        else -> cartItems.filter { it.effectiveStore?.id == selectedStoreKey }
    }
}
