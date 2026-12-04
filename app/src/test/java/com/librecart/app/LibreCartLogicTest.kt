package com.librecart.app

import com.librecart.app.data.db.CartItemEntity
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.ItemSortOption
import com.librecart.app.data.repository.AllItemsSorter
import com.librecart.app.data.repository.EnrichedCartItem
import com.librecart.app.data.repository.EnrichedGroceryItem
import com.librecart.app.data.repository.GroceryRunAnalyzer
import com.librecart.app.data.repository.StoreStopSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class LibreCartLogicTest {

    private val homeList = GroceryListEntity(id = 1, name = "Home Groceries", iconKey = "home", sortOrder = 0)
    private val travelList = GroceryListEntity(id = 2, name = "Travel", iconKey = "directions_car", sortOrder = 1)

    private val produce = CategoryEntity(id = 10, name = "Produce", sortOrder = 0)
    private val snacks = CategoryEntity(id = 11, name = "Snacks", sortOrder = 1)

    private val walmart = StoreEntity(id = 20, name = "Walmart", sortOrder = 0)
    private val aldi = StoreEntity(id = 21, name = "Aldi", sortOrder = 1)

    private val apples = GroceryItemEntity(id = 100, name = "Apples", listId = 1, categoryId = 10, storeId = 21, createdAt = 1000L)
    private val chips = GroceryItemEntity(id = 101, name = "Chips", listId = 2, categoryId = 11, storeId = 20, createdAt = 3000L)
    private val bananas = GroceryItemEntity(id = 102, name = "Bananas", listId = 1, categoryId = 10, storeId = 20, createdAt = 2000L)
    private val water = GroceryItemEntity(id = 103, name = "Water", listId = 2, categoryId = null, storeId = null, createdAt = 4000L)

    private val enrichedItems = listOf(
        EnrichedGroceryItem(apples, homeList, produce, aldi, null),
        EnrichedGroceryItem(chips, travelList, snacks, walmart, null),
        EnrichedGroceryItem(bananas, homeList, produce, walmart, null),
        EnrichedGroceryItem(water, travelList, null, null, null)
    )

    @Test
    fun sortAllItems_az_and_za() {
        val az = AllItemsSorter.sortAndSection(enrichedItems, ItemSortOption.A_Z).single().items.map { it.item.name }
        assertEquals(listOf("Apples", "Bananas", "Chips", "Water"), az)

        val za = AllItemsSorter.sortAndSection(enrichedItems, ItemSortOption.Z_A).single().items.map { it.item.name }
        assertEquals(listOf("Water", "Chips", "Bananas", "Apples"), za)
    }

    @Test
    fun sortAllItems_newest_and_oldest() {
        val newest = AllItemsSorter.sortAndSection(enrichedItems, ItemSortOption.NEWEST).single().items.map { it.item.name }
        assertEquals(listOf("Water", "Chips", "Bananas", "Apples"), newest)

        val oldest = AllItemsSorter.sortAndSection(enrichedItems, ItemSortOption.OLDEST).single().items.map { it.item.name }
        assertEquals(listOf("Apples", "Bananas", "Chips", "Water"), oldest)
    }

    @Test
    fun sortAllItems_byList_byCategory_byStore() {
        val byList = AllItemsSorter.sortAndSection(enrichedItems, ItemSortOption.BY_LIST)
        assertEquals(listOf("Home Groceries", "Travel"), byList.map { it.title })

        val byCat = AllItemsSorter.sortAndSection(enrichedItems, ItemSortOption.BY_CATEGORY)
        assertEquals(listOf("Produce", "Snacks", "Uncategorized"), byCat.map { it.title })

        val byStore = AllItemsSorter.sortAndSection(enrichedItems, ItemSortOption.BY_STORE)
        assertEquals(listOf("Walmart", "Aldi", "Any Store"), byStore.map { it.title })
    }

    @Test
    fun groceryRunAnalyzer_detectsMultipleStores_andFiltersPerStore() {
        val cart = listOf(
            EnrichedCartItem(CartItemEntity(id = 1, itemId = 100, isChecked = false), apples, homeList, produce, aldi),
            EnrichedCartItem(CartItemEntity(id = 2, itemId = 101, isChecked = true), chips, travelList, snacks, walmart),
            EnrichedCartItem(CartItemEntity(id = 3, itemId = 102, isChecked = false), bananas, homeList, produce, walmart),
            EnrichedCartItem(CartItemEntity(id = 4, itemId = 103, isChecked = false), water, travelList, null, null)
        )

        val summaries = GroceryRunAnalyzer.summarizeStores(cart)
        assertEquals(listOf("Walmart", "Aldi", "Any Store"), summaries.map { it.displayName })

        val walmartSummary = summaries[0]
        assertEquals(2, walmartSummary.totalCount)
        assertEquals(1, walmartSummary.remainingCount)
        assertEquals(1, walmartSummary.checkedCount)

        val onlyWalmart = GroceryRunAnalyzer.filterByStoreKey(cart, walmart.id)
        assertEquals(listOf("Chips", "Bananas"), onlyWalmart.map { it.item.name })

        val onlyAldi = GroceryRunAnalyzer.filterByStoreKey(cart, aldi.id)
        assertEquals(listOf("Apples"), onlyAldi.map { it.item.name })

        val onlyAny = GroceryRunAnalyzer.filterByStoreKey(cart, StoreStopSummary.UNASSIGNED_STORE_KEY)
        assertEquals(listOf("Water"), onlyAny.map { it.item.name })
    }
}
