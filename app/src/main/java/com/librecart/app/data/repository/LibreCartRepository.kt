package com.librecart.app.data.repository

import com.librecart.app.data.db.CartItemEntity
import com.librecart.app.data.db.LibreCartDatabase
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.AppPreferences
import com.librecart.app.data.storage.PhotoStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LibreCartRepository(
    private val db: LibreCartDatabase,
    private val prefs: AppPreferences,
    val photoStorage: PhotoStorage
) {
    private val seedMutex = Mutex()

    private val listDao = db.groceryListDao()
    private val categoryDao = db.categoryDao()
    private val storeDao = db.storeDao()
    private val itemDao = db.groceryItemDao()
    private val cartDao = db.cartItemDao()

    val listsFlow: Flow<List<GroceryListEntity>> = listDao.observeAll()
    val categoriesFlow: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val storesFlow: Flow<List<StoreEntity>> = storeDao.observeAll()

    val enrichedItemsFlow: Flow<List<EnrichedGroceryItem>> = combine(
        itemDao.observeAll(),
        listsFlow,
        categoriesFlow,
        storesFlow,
        cartDao.observeAll()
    ) { items, lists, categories, stores, cart ->
        val listMap = lists.associateBy { it.id }
        val categoryMap = categories.associateBy { it.id }
        val storeMap = stores.associateBy { it.id }
        val cartByItem = cart.associateBy { it.itemId }

        items.map { item ->
            EnrichedGroceryItem(
                item = item,
                list = item.listId?.let { listMap[it] },
                category = item.categoryId?.let { categoryMap[it] },
                store = item.storeId?.let { storeMap[it] },
                cartEntry = cartByItem[item.id]
            )
        }
    }

    val enrichedCartFlow: Flow<List<EnrichedCartItem>> = combine(
        cartDao.observeAll(),
        itemDao.observeAll(),
        listsFlow,
        categoriesFlow,
        storesFlow
    ) { cartItems, items, lists, categories, stores ->
        val itemMap = items.associateBy { it.id }
        val listMap = lists.associateBy { it.id }
        val categoryMap = categories.associateBy { it.id }
        val storeMap = stores.associateBy { it.id }

        cartItems.mapNotNull { cart ->
            val item = itemMap[cart.itemId] ?: return@mapNotNull null
            val effectiveStoreId = cart.overrideStoreId ?: item.storeId
            EnrichedCartItem(
                cart = cart,
                item = item,
                list = item.listId?.let { listMap[it] },
                category = item.categoryId?.let { categoryMap[it] },
                effectiveStore = effectiveStoreId?.let { storeMap[it] }
            )
        }
    }

    suspend fun ensureSeeded() = seedMutex.withLock {
        val currentPrefs = prefs.preferencesFlow.first()
        if (currentPrefs.seeded) return

        if (listDao.count() == 0) {
            listDao.insertAll(defaultLists())
        }
        if (categoryDao.count() == 0) {
            categoryDao.insertAll(defaultCategories())
        }
        if (storeDao.count() == 0) {
            storeDao.insertAll(defaultStores())
        }
        prefs.markSeeded()
    }

    // --- Grocery Lists ---
    suspend fun saveList(entity: GroceryListEntity): Long {
        return if (entity.id == 0L) {
            val nextOrder = listDao.count()
            listDao.insert(entity.copy(sortOrder = nextOrder))
        } else {
            listDao.update(entity)
            entity.id
        }
    }

    suspend fun deleteList(entity: GroceryListEntity) {
        listDao.delete(entity)
    }

    // --- Categories ---
    suspend fun saveCategory(entity: CategoryEntity, previousPhotoPath: String? = null): Long {
        if (previousPhotoPath != null && previousPhotoPath != entity.photoPath) {
            photoStorage.deletePhoto(previousPhotoPath)
        }
        return if (entity.id == 0L) {
            val nextOrder = categoryDao.count()
            categoryDao.insert(entity.copy(sortOrder = nextOrder))
        } else {
            categoryDao.update(entity)
            entity.id
        }
    }

    suspend fun deleteCategory(entity: CategoryEntity) {
        photoStorage.deletePhoto(entity.photoPath)
        categoryDao.delete(entity)
    }

    // --- Stores ---
    suspend fun saveStore(entity: StoreEntity, previousLogoPath: String? = null): Long {
        if (previousLogoPath != null && previousLogoPath != entity.logoPath) {
            photoStorage.deletePhoto(previousLogoPath)
        }
        return if (entity.id == 0L) {
            val nextOrder = storeDao.count()
            storeDao.insert(entity.copy(sortOrder = nextOrder))
        } else {
            storeDao.update(entity)
            entity.id
        }
    }

    suspend fun deleteStore(entity: StoreEntity) {
        photoStorage.deletePhoto(entity.logoPath)
        storeDao.delete(entity)
    }

    // --- Grocery Items ---
    suspend fun saveItem(
        entity: GroceryItemEntity,
        previousPhotoPath: String? = null,
        alsoAddToCart: Boolean = false
    ): Long {
        if (previousPhotoPath != null && previousPhotoPath != entity.photoPath) {
            photoStorage.deletePhoto(previousPhotoPath)
        }
        val now = System.currentTimeMillis()
        val savedId = if (entity.id == 0L) {
            itemDao.insert(entity.copy(createdAt = now, updatedAt = now))
        } else {
            itemDao.update(entity.copy(updatedAt = now))
            entity.id
        }
        if (alsoAddToCart) {
            addToCart(savedId, entity.defaultQuantity, entity.unit, entity.brandOrNote)
        }
        return savedId
    }

    suspend fun deleteItem(entity: GroceryItemEntity) {
        photoStorage.deletePhoto(entity.photoPath)
        itemDao.delete(entity)
    }

    // --- Grocery Run (Cart) ---
    suspend fun addToCart(
        itemId: Long,
        quantity: Int? = null,
        unit: String? = null,
        note: String? = null,
        overrideStoreId: Long? = null
    ) {
        val existing = cartDao.getByItemId(itemId)
        if (existing != null) {
            cartDao.update(
                existing.copy(
                    quantity = quantity ?: (existing.quantity + 1),
                    isChecked = false,
                    checkedAt = null
                )
            )
        } else {
            val item = itemDao.getById(itemId) ?: return
            cartDao.insert(
                CartItemEntity(
                    itemId = itemId,
                    quantity = (quantity ?: item.defaultQuantity).coerceAtLeast(1),
                    unit = unit ?: item.unit,
                    note = note ?: "",
                    overrideStoreId = overrideStoreId,
                    isChecked = false,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleItemInCart(item: GroceryItemEntity) {
        val existing = cartDao.getByItemId(item.id)
        if (existing != null) {
            cartDao.delete(existing)
        } else {
            addToCart(item.id, item.defaultQuantity, item.unit)
        }
    }

    suspend fun addAllFromListToCart(listId: Long) {
        val items = itemDao.getAll().filter { it.listId == listId }
        items.forEach { item ->
            if (cartDao.getByItemId(item.id) == null) {
                addToCart(item.id, item.defaultQuantity, item.unit)
            }
        }
    }

    suspend fun setCartItemChecked(cart: CartItemEntity, checked: Boolean) {
        cartDao.update(
            cart.copy(
                isChecked = checked,
                checkedAt = if (checked) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun updateCartItemQuantity(cart: CartItemEntity, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.delete(cart)
        } else {
            cartDao.update(cart.copy(quantity = newQuantity))
        }
    }

    suspend fun updateCartItemStoreOverride(cart: CartItemEntity, storeId: Long?) {
        cartDao.update(cart.copy(overrideStoreId = storeId))
    }

    suspend fun removeFromCart(cart: CartItemEntity) {
        cartDao.delete(cart)
    }

    suspend fun clearCheckedCartItems() {
        cartDao.clearChecked()
    }

    suspend fun clearAllCartItems() {
        cartDao.clearAll()
    }

    companion object {
        fun defaultLists(): List<GroceryListEntity> = listOf(
            GroceryListEntity(name = "Home Groceries", iconKey = "home", colorArgb = 0xFF2E7D32L, sortOrder = 0),
            GroceryListEntity(name = "Travel & Road Trip", iconKey = "directions_car", colorArgb = 0xFF1565C0L, sortOrder = 1),
            GroceryListEntity(name = "Bulk & Pantry", iconKey = "inventory_2", colorArgb = 0xFFEF6C00L, sortOrder = 2)
        )

        fun defaultCategories(): List<CategoryEntity> = listOf(
            CategoryEntity(name = "Produce", colorArgb = 0xFF2E7D32L, iconKey = "eco", isBuiltIn = true, sortOrder = 0),
            CategoryEntity(name = "Dairy & Eggs", colorArgb = 0xFF1E88E5L, iconKey = "egg", isBuiltIn = true, sortOrder = 1),
            CategoryEntity(name = "Meat & Seafood", colorArgb = 0xFFC62828L, iconKey = "set_meal", isBuiltIn = true, sortOrder = 2),
            CategoryEntity(name = "Bakery & Bread", colorArgb = 0xFFD97706L, iconKey = "bakery_dining", isBuiltIn = true, sortOrder = 3),
            CategoryEntity(name = "Pantry & Dry Goods", colorArgb = 0xFF795548L, iconKey = "kitchen", isBuiltIn = true, sortOrder = 4),
            CategoryEntity(name = "Frozen", colorArgb = 0xFF0288D1L, iconKey = "ac_unit", isBuiltIn = true, sortOrder = 5),
            CategoryEntity(name = "Beverages", colorArgb = 0xFF6A1B9AL, iconKey = "local_cafe", isBuiltIn = true, sortOrder = 6),
            CategoryEntity(name = "Snacks", colorArgb = 0xFFEF6C00L, iconKey = "cookie", isBuiltIn = true, sortOrder = 7),
            CategoryEntity(name = "Household", colorArgb = 0xFF00838FL, iconKey = "cleaning_services", isBuiltIn = true, sortOrder = 8),
            CategoryEntity(name = "Personal Care", colorArgb = 0xFFAD1457L, iconKey = "spa", isBuiltIn = true, sortOrder = 9),
            CategoryEntity(name = "Pet Supplies", colorArgb = 0xFF5D4037L, iconKey = "pets", isBuiltIn = true, sortOrder = 10),
            CategoryEntity(name = "Health & Pharmacy", colorArgb = 0xFF00897BL, iconKey = "medical_services", isBuiltIn = true, sortOrder = 11)
        )

        fun defaultStores(): List<StoreEntity> = listOf(
            StoreEntity(name = "Walmart", colorArgb = 0xFF0071CEL, iconKey = "storefront", isBuiltIn = true, sortOrder = 0),
            StoreEntity(name = "Costco", colorArgb = 0xFFE31837L, iconKey = "warehouse", isBuiltIn = true, sortOrder = 1),
            StoreEntity(name = "Aldi", colorArgb = 0xFF00205BL, iconKey = "shopping_bag", isBuiltIn = true, sortOrder = 2),
            StoreEntity(name = "Casey's", colorArgb = 0xFFD32F2FL, iconKey = "local_gas_station", isBuiltIn = true, sortOrder = 3),
            StoreEntity(name = "Target", colorArgb = 0xFFCC0000L, iconKey = "adjust", isBuiltIn = true, sortOrder = 4),
            StoreEntity(name = "Kroger", colorArgb = 0xFF0D47A1L, iconKey = "local_grocery_store", isBuiltIn = true, sortOrder = 5),
            StoreEntity(name = "Trader Joe's", colorArgb = 0xFFB71C1CL, iconKey = "local_florist", isBuiltIn = true, sortOrder = 6),
            StoreEntity(name = "Sam's Club", colorArgb = 0xFF0067A0L, iconKey = "store", isBuiltIn = true, sortOrder = 7)
        )
    }
}
