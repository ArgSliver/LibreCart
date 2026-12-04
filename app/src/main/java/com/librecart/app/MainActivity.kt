package com.librecart.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.ui.LibreCartViewModel
import com.librecart.app.ui.components.CategoryEditorDialog
import com.librecart.app.ui.components.FullScreenPhotoDialog
import com.librecart.app.ui.components.ItemEditorDialog
import com.librecart.app.ui.components.ListEditorDialog
import com.librecart.app.ui.components.StoreEditorDialog
import com.librecart.app.ui.screens.AllItemsScreen
import com.librecart.app.ui.screens.GroceryRunScreen
import com.librecart.app.ui.screens.ListsScreen
import com.librecart.app.ui.screens.OrganizeScreen
import com.librecart.app.ui.screens.OrganizeTab
import com.librecart.app.ui.screens.SettingsScreen
import com.librecart.app.ui.theme.LibreCartTheme
import com.librecart.app.widget.WidgetIntents
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

private data class WidgetCommand(
    val id: Long,
    val action: String,
    val listId: Long?
)

class MainActivity : ComponentActivity() {
    private val viewModel: LibreCartViewModel by viewModels {
        val app = application as LibreCartApplication
        LibreCartViewModel.Factory(app.repository, app.preferences, app.backupManager)
    }

    private val commandIdGen = AtomicLong(0L)
    private val _widgetCommand = MutableStateFlow<WidgetCommand?>(null)
    private val widgetCommand: StateFlow<WidgetCommand?> = _widgetCommand.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dispatchWidgetIntent(intent)
        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val pendingCommand by widgetCommand.collectAsStateWithLifecycle()
            LibreCartTheme(
                themeId = prefs.themeId,
                customAccentArgb = prefs.customAccentArgb
            ) {
                LibreCartAppRoot(
                    viewModel = viewModel,
                    widgetCommand = pendingCommand,
                    onConsumeWidgetCommand = { consumedId ->
                        if (_widgetCommand.value?.id == consumedId) {
                            _widgetCommand.value = null
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchWidgetIntent(intent)
    }

    private fun dispatchWidgetIntent(intent: Intent?) {
        val action = intent?.getStringExtra(WidgetIntents.EXTRA_WIDGET_ACTION) ?: return
        val listId = intent.getLongExtra(WidgetIntents.EXTRA_LIST_ID, -1L).takeIf { it > 0L }
        _widgetCommand.value = WidgetCommand(
            id = commandIdGen.incrementAndGet(),
            action = action,
            listId = listId
        )
        intent.removeExtra(WidgetIntents.EXTRA_WIDGET_ACTION)
        intent.removeExtra(WidgetIntents.EXTRA_LIST_ID)
    }
}

private enum class MainDestination(val label: String, val icon: ImageVector) {
    LISTS("Lists", Icons.Rounded.Checklist),
    GROCERY_RUN("Grocery Run", Icons.Rounded.ShoppingCart),
    ALL_ITEMS("All Items", Icons.Rounded.Inventory2),
    ORGANIZE("Organize", Icons.Rounded.Category)
}

private data class ZoomedPhoto(val path: String, val title: String, val subtitle: String?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibreCartAppRoot(
    viewModel: LibreCartViewModel,
    widgetCommand: WidgetCommand?,
    onConsumeWidgetCommand: (Long) -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val lists by viewModel.lists.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val stores by viewModel.stores.collectAsStateWithLifecycle()
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartStoreSummaries by viewModel.cartStoreSummaries.collectAsStateWithLifecycle()
    val selectedListId by viewModel.selectedListId.collectAsStateWithLifecycle()
    val selectedRunStoreKey by viewModel.selectedRunStoreKey.collectAsStateWithLifecycle()
    val snackbarEvent by viewModel.snackbarEvent.collectAsStateWithLifecycle()

    var currentDest by remember { mutableStateOf(MainDestination.LISTS) }
    var organizeTab by remember { mutableStateOf(OrganizeTab.CATEGORIES) }
    var showSettings by remember { mutableStateOf(false) }
    var openRunPickerTrigger by remember { mutableIntStateOf(0) }

    // Modal editors
    var showNewListDialog by remember { mutableStateOf(false) }
    var editingList by remember { mutableStateOf<GroceryListEntity?>(null) }

    var showNewItemDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<GroceryItemEntity?>(null) }

    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    var showNewStoreDialog by remember { mutableStateOf(false) }
    var editingStore by remember { mutableStateOf<StoreEntity?>(null) }

    var zoomedPhoto by remember { mutableStateOf<ZoomedPhoto?>(null) }

    // Handle home-screen widget deep links
    LaunchedEffect(widgetCommand?.id) {
        val cmd = widgetCommand ?: return@LaunchedEffect
        showSettings = false
        when (cmd.action) {
            WidgetIntents.ACTION_NEW_ITEM -> {
                cmd.listId?.let { viewModel.selectList(it) }
                currentDest = MainDestination.LISTS
                showNewItemDialog = true
            }
            WidgetIntents.ACTION_OPEN_LIST -> {
                cmd.listId?.let { viewModel.selectList(it) }
                currentDest = MainDestination.LISTS
            }
            WidgetIntents.ACTION_OPEN_RUN -> {
                currentDest = MainDestination.GROCERY_RUN
            }
            WidgetIntents.ACTION_CREATE_RUN -> {
                currentDest = MainDestination.GROCERY_RUN
                openRunPickerTrigger += 1
            }
            WidgetIntents.ACTION_OPEN_ALL_ITEMS -> {
                currentDest = MainDestination.ALL_ITEMS
            }
        }
        onConsumeWidgetCommand(cmd.id)
    }

    // Snackbar with Undo button support
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarEvent?.id) {
        val event = snackbarEvent ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        val result = snackbarHostState.showSnackbar(
            message = event.message,
            actionLabel = event.actionLabel,
            withDismissAction = false,
            duration = if (event.actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.executeSnackbarAction(event)
        } else {
            viewModel.executeSnackbarDismiss(event)
        }
        viewModel.consumeSnackbar(event.id)
    }

    // Optional battery-conscious screen awake flag only when in Grocery Run and opted-in
    val activity = LocalContext.current as? Activity
    val keepAwakeNow = !showSettings && currentDest == MainDestination.GROCERY_RUN && prefs.keepScreenAwakeInRun
    DisposableEffect(activity, keepAwakeNow) {
        if (keepAwakeNow) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    if (showSettings) {
        SettingsScreen(
            prefs = prefs,
            onBack = { showSettings = false },
            onSelectTheme = viewModel::setTheme,
            onSelectCustomAccent = viewModel::setCustomAccent,
            onCategoryDisplayPrefChange = viewModel::setCategoryDisplayPreference,
            onKeepScreenAwakeChange = viewModel::setKeepScreenAwakeInRun,
            onCompactCardsChange = viewModel::setCompactCards,
            onExportBackup = viewModel::exportBackup,
            onImportBackup = viewModel::importBackup
        )
        return
    }

    val remainingInCart = remember(cartItems) { cartItems.count { !it.cart.isChecked } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (currentDest == MainDestination.LISTS) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_librecart_logo),
                                contentDescription = "LibreCart logo",
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = when (currentDest) {
                                MainDestination.LISTS -> "LibreCart"
                                MainDestination.GROCERY_RUN -> "Grocery Run"
                                MainDestination.ALL_ITEMS -> "All Saved Items (${allItems.size})"
                                MainDestination.ORGANIZE -> "Categories & Stores"
                            }
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings & Themes")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (currentDest) {
                        MainDestination.LISTS,
                        MainDestination.GROCERY_RUN,
                        MainDestination.ALL_ITEMS -> showNewItemDialog = true
                        MainDestination.ORGANIZE -> {
                            if (organizeTab == OrganizeTab.CATEGORIES) showNewCategoryDialog = true
                            else showNewStoreDialog = true
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = when (currentDest) {
                        MainDestination.ORGANIZE -> if (organizeTab == OrganizeTab.CATEGORIES) "Add Category" else "Add Store"
                        else -> "Add Grocery Item"
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                MainDestination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentDest == dest,
                        onClick = { currentDest = dest },
                        icon = {
                            if (dest == MainDestination.GROCERY_RUN && remainingInCart > 0) {
                                BadgedBox(badge = { Badge { Text(remainingInCart.toString()) } }) {
                                    Icon(dest.icon, contentDescription = dest.label)
                                }
                            } else {
                                Icon(dest.icon, contentDescription = dest.label)
                            }
                        },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentDest) {
                MainDestination.LISTS -> ListsScreen(
                    lists = lists,
                    selectedListId = selectedListId,
                    allItems = allItems,
                    categoryDisplayPref = prefs.categoryDisplayPreference,
                    groupByCategory = prefs.groupListsByCategory,
                    compactCards = prefs.compactCards,
                    onSelectList = viewModel::selectList,
                    onAddList = { showNewListDialog = true },
                    onEditList = { editingList = it },
                    onAddAllToRun = viewModel::addAllFromListToCart,
                    onToggleGroupByCategory = viewModel::setGroupListsByCategory,
                    onEditItem = { editingItem = it },
                    onDeleteItem = viewModel::deleteItem,
                    onToggleItemInCart = viewModel::toggleItemInCart,
                    onZoomPhoto = { p, t, s -> zoomedPhoto = ZoomedPhoto(p, t, s) }
                )

                MainDestination.GROCERY_RUN -> GroceryRunScreen(
                    cartItems = cartItems,
                    storeSummaries = cartStoreSummaries,
                    selectedStoreKey = selectedRunStoreKey,
                    allSavedItems = allItems,
                    stores = stores,
                    categoryDisplayPref = prefs.categoryDisplayPreference,
                    groupByCategory = prefs.groupRunByCategory,
                    compactCards = prefs.compactCards,
                    onSelectStoreKey = viewModel::selectRunStoreKey,
                    onToggleGroupByCategory = viewModel::setGroupRunByCategory,
                    onSetChecked = viewModel::setCartChecked,
                    onUpdateQuantity = viewModel::updateCartQuantity,
                    onUpdateStoreOverride = viewModel::updateCartStoreOverride,
                    onRemoveFromCart = viewModel::removeFromCart,
                    onAddSavedItemToCart = viewModel::addItemToCart,
                    onClearChecked = viewModel::clearCheckedCartItems,
                    onClearAll = viewModel::clearAllCartItems,
                    onZoomPhoto = { p, t, s -> zoomedPhoto = ZoomedPhoto(p, t, s) },
                    openPickerTrigger = openRunPickerTrigger
                )

                MainDestination.ALL_ITEMS -> AllItemsScreen(
                    allItems = allItems,
                    lists = lists,
                    categories = categories,
                    stores = stores,
                    currentSort = prefs.allItemsSort,
                    categoryDisplayPref = prefs.categoryDisplayPreference,
                    compactCards = prefs.compactCards,
                    onSortChange = viewModel::setAllItemsSort,
                    onEditItem = { editingItem = it },
                    onToggleItemInCart = viewModel::toggleItemInCart,
                    onZoomPhoto = { p, t, s -> zoomedPhoto = ZoomedPhoto(p, t, s) }
                )

                MainDestination.ORGANIZE -> OrganizeScreen(
                    activeTab = organizeTab,
                    onTabChange = { organizeTab = it },
                    categories = categories,
                    stores = stores,
                    allItems = allItems,
                    categoryDisplayPref = prefs.categoryDisplayPreference,
                    onEditCategory = { editingCategory = it },
                    onEditStore = { editingStore = it }
                )
            }
        }
    }

    // --- Dialogs ---
    if (showNewListDialog) {
        ListEditorDialog(
            onDismiss = { showNewListDialog = false },
            onSave = {
                viewModel.saveList(it)
                showNewListDialog = false
            }
        )
    }

    editingList?.let { target ->
        ListEditorDialog(
            initial = target,
            onDismiss = { editingList = null },
            onSave = {
                viewModel.saveList(it)
                editingList = null
            },
            onDelete = {
                viewModel.deleteList(it)
                editingList = null
            }
        )
    }

    if (showNewItemDialog) {
        ItemEditorDialog(
            defaultListId = selectedListId,
            lists = lists,
            categories = categories,
            stores = stores,
            photoStorage = viewModel.photoStorage,
            onDismiss = { showNewItemDialog = false },
            onSave = { entity, prevPhoto, addToCart ->
                viewModel.saveItem(entity, prevPhoto, addToCart)
                showNewItemDialog = false
            }
        )
    }

    editingItem?.let { target ->
        ItemEditorDialog(
            initial = target,
            lists = lists,
            categories = categories,
            stores = stores,
            photoStorage = viewModel.photoStorage,
            onDismiss = { editingItem = null },
            onSave = { entity, prevPhoto, addToCart ->
                viewModel.saveItem(entity, prevPhoto, addToCart)
                editingItem = null
            },
            onDelete = {
                viewModel.deleteItem(it)
                editingItem = null
            }
        )
    }

    if (showNewCategoryDialog) {
        CategoryEditorDialog(
            photoStorage = viewModel.photoStorage,
            onDismiss = { showNewCategoryDialog = false },
            onSave = { entity, prevPhoto ->
                viewModel.saveCategory(entity, prevPhoto)
                showNewCategoryDialog = false
            }
        )
    }

    editingCategory?.let { target ->
        CategoryEditorDialog(
            initial = target,
            photoStorage = viewModel.photoStorage,
            onDismiss = { editingCategory = null },
            onSave = { entity, prevPhoto ->
                viewModel.saveCategory(entity, prevPhoto)
                editingCategory = null
            },
            onDelete = {
                viewModel.deleteCategory(it)
                editingCategory = null
            }
        )
    }

    if (showNewStoreDialog) {
        StoreEditorDialog(
            photoStorage = viewModel.photoStorage,
            onDismiss = { showNewStoreDialog = false },
            onSave = { entity, prevLogo ->
                viewModel.saveStore(entity, prevLogo)
                showNewStoreDialog = false
            }
        )
    }

    editingStore?.let { target ->
        StoreEditorDialog(
            initial = target,
            photoStorage = viewModel.photoStorage,
            onDismiss = { editingStore = null },
            onSave = { entity, prevLogo ->
                viewModel.saveStore(entity, prevLogo)
                editingStore = null
            },
            onDelete = {
                viewModel.deleteStore(it)
                editingStore = null
            }
        )
    }

    zoomedPhoto?.let { photo ->
        FullScreenPhotoDialog(
            photoPath = photo.path,
            title = photo.title,
            subtitle = photo.subtitle,
            onDismiss = { zoomedPhoto = null }
        )
    }
}
