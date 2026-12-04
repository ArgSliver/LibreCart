package com.librecart.app.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.librecart.app.data.backup.BackupManager
import com.librecart.app.data.db.CartItemEntity
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.AppPreferences
import com.librecart.app.data.prefs.AppThemeId
import com.librecart.app.data.prefs.CategoryDisplayPreference
import com.librecart.app.data.prefs.ItemSortOption
import com.librecart.app.data.prefs.UserPreferences
import com.librecart.app.data.repository.EnrichedCartItem
import com.librecart.app.data.repository.EnrichedGroceryItem
import com.librecart.app.data.repository.GroceryRunAnalyzer
import com.librecart.app.data.repository.LibreCartRepository
import com.librecart.app.data.repository.StoreStopSummary
import com.librecart.app.data.storage.PhotoStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

data class SnackbarEvent(
    val id: Long,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (suspend () -> Unit)? = null,
    val onDismissedWithoutAction: (suspend () -> Unit)? = null
)

class LibreCartViewModel(
    private val repository: LibreCartRepository,
    private val prefs: AppPreferences,
    private val backupManager: BackupManager
) : ViewModel() {

    private val eventIdGen = AtomicLong(0L)

    val photoStorage: PhotoStorage get() = repository.photoStorage

    val preferences: StateFlow<UserPreferences> = prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val lists: StateFlow<List<GroceryListEntity>> = repository.listsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<CategoryEntity>> = repository.categoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stores: StateFlow<List<StoreEntity>> = repository.storesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allItems: StateFlow<List<EnrichedGroceryItem>> = repository.enrichedItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<EnrichedCartItem>> = repository.enrichedCartFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartStoreSummaries: StateFlow<List<StoreStopSummary>> = cartItems
        .map { GroceryRunAnalyzer.summarizeStores(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedListId = MutableStateFlow<Long?>(null)
    val selectedListId: StateFlow<Long?> = _selectedListId.asStateFlow()

    private val _selectedRunStoreKey = MutableStateFlow(StoreStopSummary.ALL_STORES_KEY)
    val selectedRunStoreKey: StateFlow<Long> = _selectedRunStoreKey.asStateFlow()

    private val _snackbarEvent = MutableStateFlow<SnackbarEvent?>(null)
    val snackbarEvent: StateFlow<SnackbarEvent?> = _snackbarEvent.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            lists.collect { currentLists ->
                val current = _selectedListId.value
                if (currentLists.isNotEmpty() && (current == null || currentLists.none { it.id == current })) {
                    _selectedListId.value = currentLists.first().id
                } else if (currentLists.isEmpty()) {
                    _selectedListId.value = null
                }
            }
        }
        viewModelScope.launch {
            cartStoreSummaries.collect { summaries ->
                val key = _selectedRunStoreKey.value
                if (key != StoreStopSummary.ALL_STORES_KEY && summaries.none { it.storeIdKey == key }) {
                    _selectedRunStoreKey.value = StoreStopSummary.ALL_STORES_KEY
                }
            }
        }
    }

    fun selectList(listId: Long) {
        _selectedListId.value = listId
    }

    fun selectRunStoreKey(storeKey: Long) {
        _selectedRunStoreKey.value = storeKey
    }

    fun consumeSnackbar(eventId: Long) {
        if (_snackbarEvent.value?.id == eventId) {
            _snackbarEvent.value = null
        }
    }

    fun executeSnackbarAction(event: SnackbarEvent) {
        viewModelScope.launch {
            event.onAction?.invoke()
        }
    }

    fun executeSnackbarDismiss(event: SnackbarEvent) {
        viewModelScope.launch {
            event.onDismissedWithoutAction?.invoke()
        }
    }

    private fun postEvent(
        message: String,
        actionLabel: String? = null,
        onAction: (suspend () -> Unit)? = null,
        onDismissedWithoutAction: (suspend () -> Unit)? = null
    ) {
        // Finalize any pending deferred cleanup before replacing an active snackbar
        val previous = _snackbarEvent.value
        if (previous?.onDismissedWithoutAction != null) {
            viewModelScope.launch { previous.onDismissedWithoutAction.invoke() }
        }
        _snackbarEvent.value = SnackbarEvent(
            id = eventIdGen.incrementAndGet(),
            message = message,
            actionLabel = actionLabel,
            onAction = onAction,
            onDismissedWithoutAction = onDismissedWithoutAction
        )
    }

    // --- Lists ---
    fun saveList(entity: GroceryListEntity) {
        viewModelScope.launch {
            val id = repository.saveList(entity)
            if (entity.id == 0L) {
                _selectedListId.value = id
            }
        }
    }

    fun deleteList(entity: GroceryListEntity) {
        viewModelScope.launch {
            val snapshot = repository.deleteListForUndo(entity)
            postEvent(
                message = "Deleted list \"${entity.name}\"",
                actionLabel = "Undo",
                onAction = {
                    repository.restoreList(snapshot)
                    _selectedListId.value = snapshot.list.id
                }
            )
        }
    }

    // --- Categories ---
    fun saveCategory(entity: CategoryEntity, previousPhotoPath: String? = null) {
        viewModelScope.launch {
            repository.saveCategory(entity, previousPhotoPath)
        }
    }

    fun deleteCategory(entity: CategoryEntity) {
        viewModelScope.launch {
            val snapshot = repository.deleteCategoryForUndo(entity)
            postEvent(
                message = "Deleted category \"${entity.name}\"",
                actionLabel = "Undo",
                onAction = { repository.restoreCategory(snapshot) },
                onDismissedWithoutAction = { repository.finalizePhotoDeletion(entity.photoPath) }
            )
        }
    }

    // --- Stores ---
    fun saveStore(entity: StoreEntity, previousLogoPath: String? = null) {
        viewModelScope.launch {
            repository.saveStore(entity, previousLogoPath)
        }
    }

    fun deleteStore(entity: StoreEntity) {
        viewModelScope.launch {
            val snapshot = repository.deleteStoreForUndo(entity)
            postEvent(
                message = "Deleted store \"${entity.name}\"",
                actionLabel = "Undo",
                onAction = { repository.restoreStore(snapshot) },
                onDismissedWithoutAction = { repository.finalizePhotoDeletion(entity.logoPath) }
            )
        }
    }

    // --- Items ---
    fun saveItem(
        entity: GroceryItemEntity,
        previousPhotoPath: String? = null,
        alsoAddToCart: Boolean = false
    ) {
        viewModelScope.launch {
            repository.saveItem(entity, previousPhotoPath, alsoAddToCart)
        }
    }

    fun deleteItem(entity: GroceryItemEntity) {
        viewModelScope.launch {
            val snapshot = repository.deleteItemForUndo(entity)
            postEvent(
                message = "Deleted \"${entity.name}\"",
                actionLabel = "Undo",
                onAction = { repository.restoreItem(snapshot) },
                onDismissedWithoutAction = { repository.finalizePhotoDeletion(entity.photoPath) }
            )
        }
    }

    // --- Grocery Run (Cart) ---
    fun toggleItemInCart(item: GroceryItemEntity) {
        viewModelScope.launch {
            repository.toggleItemInCart(item)
        }
    }

    fun addItemToCart(item: GroceryItemEntity) {
        viewModelScope.launch {
            repository.addToCart(item.id, item.defaultQuantity, item.unit)
            postEvent("Added \"${item.name}\" to Grocery Run")
        }
    }

    fun addAllFromListToCart(list: GroceryListEntity) {
        viewModelScope.launch {
            repository.addAllFromListToCart(list.id)
            postEvent("Added items from \"${list.name}\" to Grocery Run")
        }
    }

    fun setCartChecked(cart: CartItemEntity, checked: Boolean) {
        viewModelScope.launch {
            repository.setCartItemChecked(cart, checked)
        }
    }

    fun updateCartQuantity(cart: CartItemEntity, newQuantity: Int) {
        viewModelScope.launch {
            if (newQuantity <= 0) {
                removeFromCart(cart)
            } else {
                repository.updateCartItemQuantity(cart, newQuantity)
            }
        }
    }

    fun updateCartStoreOverride(cart: CartItemEntity, storeId: Long?) {
        viewModelScope.launch {
            repository.updateCartItemStoreOverride(cart, storeId)
        }
    }

    fun removeFromCart(cart: CartItemEntity) {
        viewModelScope.launch {
            val itemName = allItems.value.firstOrNull { it.item.id == cart.itemId }?.item?.name ?: "item"
            repository.removeFromCart(cart)
            postEvent(
                message = "Removed \"$itemName\" from Grocery Run",
                actionLabel = "Undo",
                onAction = { repository.restoreCartItems(listOf(cart)) }
            )
        }
    }

    fun clearCheckedCartItems() {
        viewModelScope.launch {
            val cleared = repository.clearCheckedCartItemsForUndo()
            if (cleared.isNotEmpty()) {
                postEvent(
                    message = "Cleared ${cleared.size} checked ${if (cleared.size == 1) "item" else "items"}",
                    actionLabel = "Undo",
                    onAction = { repository.restoreCartItems(cleared) }
                )
            }
        }
    }

    fun clearAllCartItems() {
        viewModelScope.launch {
            val cleared = repository.clearAllCartItemsForUndo()
            if (cleared.isNotEmpty()) {
                postEvent(
                    message = "Cleared Grocery Run (${cleared.size} ${if (cleared.size == 1) "item" else "items"})",
                    actionLabel = "Undo",
                    onAction = { repository.restoreCartItems(cleared) }
                )
            }
        }
    }

    // --- Preferences ---
    fun setTheme(themeId: AppThemeId) {
        viewModelScope.launch { prefs.setTheme(themeId) }
    }

    fun setCustomAccent(argb: Long?) {
        viewModelScope.launch { prefs.setCustomAccent(argb) }
    }

    fun setCategoryDisplayPreference(pref: CategoryDisplayPreference) {
        viewModelScope.launch { prefs.setCategoryDisplayPreference(pref) }
    }

    fun setKeepScreenAwakeInRun(enabled: Boolean) {
        viewModelScope.launch { prefs.setKeepScreenAwakeInRun(enabled) }
    }

    fun setCompactCards(compact: Boolean) {
        viewModelScope.launch { prefs.setCompactCards(compact) }
    }

    fun setGroupListsByCategory(group: Boolean) {
        viewModelScope.launch { prefs.setGroupListsByCategory(group) }
    }

    fun setGroupRunByCategory(group: Boolean) {
        viewModelScope.launch { prefs.setGroupRunByCategory(group) }
    }

    fun setAllItemsSort(sort: ItemSortOption) {
        viewModelScope.launch { prefs.setAllItemsSort(sort) }
    }

    // --- Offline Backup ---
    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val result = backupManager.exportToUri(uri, includePhotos = true)
            result.onSuccess { count ->
                postEvent("Exported offline backup ($count items + photos)")
            }.onFailure { err ->
                postEvent("Backup failed: ${err.message ?: "Unknown error"}")
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val result = backupManager.importFromUri(uri)
            result.onSuccess { count ->
                repository.notifyExternalChange()
                postEvent("Restored backup ($count items)")
            }.onFailure { err ->
                postEvent("Restore failed: ${err.message ?: "Invalid file"}")
            }
        }
    }

    class Factory(
        private val repository: LibreCartRepository,
        private val prefs: AppPreferences,
        private val backupManager: BackupManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibreCartViewModel(repository, prefs, backupManager) as T
        }
    }
}
