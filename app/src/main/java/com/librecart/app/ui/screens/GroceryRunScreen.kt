package com.librecart.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.librecart.app.data.db.CartItemEntity
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.CategoryDisplayPreference
import com.librecart.app.data.repository.EnrichedCartItem
import com.librecart.app.data.repository.EnrichedGroceryItem
import com.librecart.app.data.repository.GroceryRunAnalyzer
import com.librecart.app.data.repository.StoreStopSummary
import com.librecart.app.ui.components.CategoryAvatar
import com.librecart.app.ui.components.CategoryPill
import com.librecart.app.ui.components.LocalPhotoImage
import com.librecart.app.ui.components.StoreAvatar
import com.librecart.app.ui.components.StorePill
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroceryRunScreen(
    cartItems: List<EnrichedCartItem>,
    storeSummaries: List<StoreStopSummary>,
    selectedStoreKey: Long,
    allSavedItems: List<EnrichedGroceryItem>,
    stores: List<StoreEntity>,
    categoryDisplayPref: CategoryDisplayPreference,
    groupByCategory: Boolean,
    compactCards: Boolean,
    onSelectStoreKey: (Long) -> Unit,
    onToggleGroupByCategory: (Boolean) -> Unit,
    onSetChecked: (CartItemEntity, Boolean) -> Unit,
    onUpdateQuantity: (CartItemEntity, Int) -> Unit,
    onUpdateStoreOverride: (CartItemEntity, Long?) -> Unit,
    onRemoveFromCart: (CartItemEntity) -> Unit,
    onAddSavedItemToCart: (GroceryItemEntity) -> Unit,
    onClearChecked: () -> Unit,
    onClearAll: () -> Unit,
    onZoomPhoto: (path: String, title: String, subtitle: String?) -> Unit,
    openPickerTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    var storeDropdownExpanded by remember { mutableStateOf(false) }
    var showCheckedSection by remember { mutableStateOf(true) }
    var showAddFromCatalogDialog by remember { mutableStateOf(false) }
    var showClearAllConfirm by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(openPickerTrigger) {
        if (openPickerTrigger > 0) {
            showAddFromCatalogDialog = true
        }
    }

    val filteredItems = remember(cartItems, selectedStoreKey) {
        GroceryRunAnalyzer.filterByStoreKey(cartItems, selectedStoreKey)
    }
    val uncheckedItems = remember(filteredItems) { filteredItems.filter { !it.cart.isChecked } }
    val checkedItems = remember(filteredItems) { filteredItems.filter { it.cart.isChecked } }

    val totalFiltered = filteredItems.size
    val checkedFiltered = checkedItems.size
    val progress = if (totalFiltered > 0) checkedFiltered.toFloat() / totalFiltered.toFloat() else 0f

    val namedStoresCount = remember(storeSummaries) { storeSummaries.count { it.store != null } }

    val selectedStoreSummary = remember(storeSummaries, selectedStoreKey) {
        storeSummaries.firstOrNull { it.storeIdKey == selectedStoreKey }
    }

    val groupedUnchecked: List<Pair<CategoryEntity?, List<EnrichedCartItem>>> = remember(uncheckedItems, groupByCategory) {
        if (!groupByCategory) {
            listOf(null to uncheckedItems.sortedBy { it.item.name.lowercase() })
        } else {
            uncheckedItems.groupBy { it.category }
                .entries
                .sortedWith(compareBy<Map.Entry<CategoryEntity?, List<EnrichedCartItem>>>(
                    { it.key == null },
                    { it.key?.sortOrder ?: Int.MAX_VALUE },
                    { it.key?.name?.lowercase() ?: "zzz" }
                ))
                .map { it.key to it.value.sortedBy { c -> c.item.name.lowercase() } }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingCart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text("Your Grocery Run is empty", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Add items from your lists or saved catalog before heading out. LibreCart will automatically group your stops by store!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    FilledTonalButton(onClick = { showAddFromCatalogDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Items for This Run")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Multi-Store Auto-Detection Summary Banner
                item(key = "store_stops_banner") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val stopHeadline = when {
                                        namedStoresCount > 1 -> "Multi-store run: $namedStoresCount stores"
                                        namedStoresCount == 1 -> "1 store on this run"
                                        else -> "Grocery Run (${cartItems.size} items)"
                                    }
                                    Text(
                                        text = stopHeadline,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    val storesLine = storeSummaries.joinToString(" • ") {
                                        "${it.displayName} (${it.remainingCount} left)"
                                    }
                                    Text(
                                        text = storesLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                IconButton(onClick = { showAddFromCatalogDialog = true }) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Add saved items to run",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            // Quick interactive store stop pills
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                storeSummaries.forEach { summary ->
                                    val selected = selectedStoreKey == summary.storeIdKey
                                    val color = summary.store?.let { Color(it.colorArgb.toInt()) }
                                        ?: MaterialTheme.colorScheme.secondary
                                    Surface(
                                        onClick = {
                                            onSelectStoreKey(
                                                if (selected) StoreStopSummary.ALL_STORES_KEY else summary.storeIdKey
                                            )
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) color else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, color.copy(alpha = 0.6f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            StoreAvatar(store = summary.store, size = 18.dp)
                                            Text(
                                                text = "${summary.displayName} (${summary.remainingCount}/${summary.totalCount})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Per-Store Dropdown Selector + Group / Clear controls
                item(key = "store_dropdown_row") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { storeDropdownExpanded = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                if (selectedStoreKey == StoreStopSummary.ALL_STORES_KEY) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(20.dp))
                                } else {
                                    StoreAvatar(store = selectedStoreSummary?.store, size = 22.dp)
                                }
                                Spacer(Modifier.width(10.dp))
                                val dropdownText = if (selectedStoreKey == StoreStopSummary.ALL_STORES_KEY) {
                                    "All Stores (${cartItems.count { !it.cart.isChecked }} left of ${cartItems.size})"
                                } else {
                                    "${selectedStoreSummary?.displayName ?: "Store"} (${selectedStoreSummary?.remainingCount ?: 0} left of ${selectedStoreSummary?.totalCount ?: 0})"
                                }
                                Text(
                                    text = dropdownText,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select store")
                            }

                            DropdownMenu(
                                expanded = storeDropdownExpanded,
                                onDismissRequest = { storeDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.88f)
                            ) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
                                    text = { Text("All Stores (${cartItems.size} items)") },
                                    onClick = {
                                        onSelectStoreKey(StoreStopSummary.ALL_STORES_KEY)
                                        storeDropdownExpanded = false
                                    }
                                )
                                storeSummaries.forEach { summary ->
                                    DropdownMenuItem(
                                        leadingIcon = { StoreAvatar(store = summary.store, size = 24.dp) },
                                        text = {
                                            Text("${summary.displayName} — ${summary.remainingCount} left / ${summary.totalCount} total")
                                        },
                                        onClick = {
                                            onSelectStoreKey(summary.storeIdKey)
                                            storeDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Progress bar
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$checkedFiltered of $totalFiltered grabbed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }

                        // Group by category + actions row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = groupByCategory,
                                onClick = { onToggleGroupByCategory(!groupByCategory) },
                                label = { Text("By Category") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (cartItems.any { it.cart.isChecked }) {
                                    TextButton(onClick = onClearChecked) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Clear Checked")
                                    }
                                }
                                IconButton(onClick = { showClearAllConfirm = true }) {
                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear entire run")
                                }
                            }
                        }
                    }
                }

                // Unchecked ("To Grab") items
                if (uncheckedItems.isEmpty()) {
                    item(key = "all_grabbed_card") {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Everything for this store is checked off!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                } else {
                    groupedUnchecked.forEach { (category, group) ->
                        if (groupByCategory) {
                            item(key = "run_cat_${category?.id ?: -1}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (category != null) {
                                        CategoryAvatar(
                                            category = category,
                                            displayPref = categoryDisplayPref,
                                            size = 26.dp
                                        )
                                    }
                                    Text(
                                        text = category?.name ?: "Uncategorized",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${group.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(group, key = { "cart_${it.cart.id}" }) { entry ->
                            CartItemCard(
                                entry = entry,
                                stores = stores,
                                categoryDisplayPref = categoryDisplayPref,
                                showCategoryPill = !groupByCategory,
                                compact = compactCards,
                                onCheckedChange = { onSetChecked(entry.cart, it) },
                                onQuantityChange = { onUpdateQuantity(entry.cart, it) },
                                onStoreOverride = { onUpdateStoreOverride(entry.cart, it) },
                                onRemove = { onRemoveFromCart(entry.cart) },
                                onZoomPhoto = onZoomPhoto
                            )
                        }
                    }
                }

                // Checked ("In Cart") collapsible section
                if (checkedItems.isNotEmpty()) {
                    item(key = "checked_section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showCheckedSection = !showCheckedSection }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "In Cart / Checked (${checkedItems.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = if (showCheckedSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle checked items",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (showCheckedSection) {
                        items(checkedItems, key = { "checked_${it.cart.id}" }) { entry ->
                            CartItemCard(
                                entry = entry,
                                stores = stores,
                                categoryDisplayPref = categoryDisplayPref,
                                showCategoryPill = true,
                                compact = compactCards,
                                onCheckedChange = { onSetChecked(entry.cart, it) },
                                onQuantityChange = { onUpdateQuantity(entry.cart, it) },
                                onStoreOverride = { onUpdateStoreOverride(entry.cart, it) },
                                onRemove = { onRemoveFromCart(entry.cart) },
                                onZoomPhoto = onZoomPhoto
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddFromCatalogDialog) {
        QuickAddToRunDialog(
            allSavedItems = allSavedItems,
            onAdd = onAddSavedItemToCart,
            onDismiss = { showAddFromCatalogDialog = false }
        )
    }

    if (showClearAllConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            title = { Text("Clear Grocery Run?") },
            text = { Text("This empties your current cart. All your saved items stay safely in your lists and catalog.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearAllConfirm = false
                    }
                ) {
                    Text("Clear Run", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CartItemCard(
    entry: EnrichedCartItem,
    stores: List<StoreEntity>,
    categoryDisplayPref: CategoryDisplayPreference,
    showCategoryPill: Boolean,
    compact: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onStoreOverride: (Long?) -> Unit,
    onRemove: () -> Unit,
    onZoomPhoto: (path: String, title: String, subtitle: String?) -> Unit
) {
    val item = entry.item
    val cart = entry.cart
    val hasPhoto = !item.photoPath.isNullOrBlank() && File(item.photoPath).exists()
    var showStorePicker by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (cart.isChecked) 0.62f else 1f),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!cart.isChecked) }
                .padding(horizontal = 8.dp, vertical = if (compact) 7.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = cart.isChecked,
                onCheckedChange = onCheckedChange
            )

            if (hasPhoto) {
                LocalPhotoImage(
                    path = item.photoPath!!,
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(if (compact) 44.dp else 56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable {
                            onZoomPhoto(item.photoPath, item.name, item.brandOrNote.ifBlank { entry.effectiveStore?.name })
                        }
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (cart.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val detailText = listOfNotNull(
                    item.brandOrNote.takeIf { it.isNotBlank() },
                    cart.note.takeIf { it.isNotBlank() && it != item.brandOrNote }
                ).joinToString(" • ")
                if (detailText.isNotBlank()) {
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showCategoryPill && entry.category != null) {
                        CategoryPill(category = entry.category, displayPref = categoryDisplayPref)
                    }

                    Box {
                        val effectiveStore = entry.effectiveStore
                        if (effectiveStore != null) {
                            StorePill(
                                store = effectiveStore,
                                modifier = Modifier.clickable { showStorePicker = true }
                            )
                        } else {
                            Surface(
                                onClick = { showStorePicker = true },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "Any Store",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showStorePicker,
                            onDismissRequest = { showStorePicker = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Use item default (${stores.firstOrNull { it.id == item.storeId }?.name ?: "Any Store"})") },
                                onClick = {
                                    onStoreOverride(null)
                                    showStorePicker = false
                                }
                            )
                            stores.forEach { s ->
                                DropdownMenuItem(
                                    leadingIcon = { StoreAvatar(store = s, size = 20.dp) },
                                    text = { Text(s.name) },
                                    onClick = {
                                        onStoreOverride(s.id)
                                        showStorePicker = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Quantity stepper & remove
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onQuantityChange(cart.quantity - 1) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = if (cart.unit.isNotBlank()) "${cart.quantity} ${cart.unit}" else "${cart.quantity}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(
                        onClick = { onQuantityChange(cart.quantity + 1) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Remove from run",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddToRunDialog(
    allSavedItems: List<EnrichedGroceryItem>,
    onAdd: (GroceryItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val candidates = remember(allSavedItems, query) {
        val q = query.trim().lowercase()
        allSavedItems
            .filter { !it.isInCart }
            .filter {
                q.isEmpty() ||
                    it.item.name.lowercase().contains(q) ||
                    (it.store?.name?.lowercase()?.contains(q) == true) ||
                    (it.category?.name?.lowercase()?.contains(q) == true)
            }
            .sortedBy { it.item.name.lowercase() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Saved Items to Run") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search saved items...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (candidates.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (allSavedItems.isEmpty()) "No saved items yet. Add items in Lists or All Items first!"
                            else "All matching items are already in your Grocery Run!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(candidates, key = { it.item.id }) { enriched ->
                            Surface(
                                onClick = { onAdd(enriched.item) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(enriched.item.name, style = MaterialTheme.typography.titleSmall)
                                        val meta = listOfNotNull(
                                            enriched.store?.name,
                                            enriched.category?.name,
                                            enriched.list?.name
                                        ).joinToString(" • ")
                                        if (meta.isNotBlank()) {
                                            Text(
                                                text = meta,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Add",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}
