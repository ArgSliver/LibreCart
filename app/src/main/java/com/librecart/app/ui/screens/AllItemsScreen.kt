package com.librecart.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.CategoryDisplayPreference
import com.librecart.app.data.prefs.ItemSortOption
import com.librecart.app.data.repository.AllItemsSorter
import com.librecart.app.data.repository.EnrichedGroceryItem
import com.librecart.app.ui.components.CategoryAvatar
import com.librecart.app.ui.components.StoreAvatar
import com.librecart.app.ui.icons.AppIcons

@Composable
fun AllItemsScreen(
    allItems: List<EnrichedGroceryItem>,
    lists: List<GroceryListEntity>,
    categories: List<CategoryEntity>,
    stores: List<StoreEntity>,
    currentSort: ItemSortOption,
    categoryDisplayPref: CategoryDisplayPreference,
    compactCards: Boolean,
    onSortChange: (ItemSortOption) -> Unit,
    onEditItem: (GroceryItemEntity) -> Unit,
    onToggleItemInCart: (GroceryItemEntity) -> Unit,
    onZoomPhoto: (path: String, title: String, subtitle: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var filterListId by remember { mutableStateOf<Long?>(null) }
    var filterCategoryId by remember { mutableStateOf<Long?>(null) }
    var filterStoreId by remember { mutableStateOf<Long?>(null) }
    var listFilterMenu by remember { mutableStateOf(false) }
    var catFilterMenu by remember { mutableStateOf(false) }
    var storeFilterMenu by remember { mutableStateOf(false) }

    val filtered = remember(allItems, searchQuery, filterListId, filterCategoryId, filterStoreId) {
        val q = searchQuery.trim().lowercase()
        allItems.filter { e ->
            (filterListId == null || e.item.listId == filterListId) &&
                (filterCategoryId == null || e.item.categoryId == filterCategoryId) &&
                (filterStoreId == null || e.item.storeId == filterStoreId) &&
                (q.isEmpty() ||
                    e.item.name.lowercase().contains(q) ||
                    e.item.brandOrNote.lowercase().contains(q) ||
                    (e.category?.name?.lowercase()?.contains(q) == true) ||
                    (e.store?.name?.lowercase()?.contains(q) == true) ||
                    (e.list?.name?.lowercase()?.contains(q) == true))
        }
    }

    val sections = remember(filtered, currentSort) {
        AllItemsSorter.sortAndSection(filtered, currentSort)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Search + Sort row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search all saved items...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )

            Box {
                OutlinedButton(
                    onClick = { sortMenuExpanded = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sort", style = MaterialTheme.typography.labelLarge)
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    ItemSortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            trailingIcon = {
                                if (option == currentSort) {
                                    Icon(Icons.Rounded.Check, contentDescription = null)
                                }
                            },
                            onClick = {
                                onSortChange(option)
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Active sort + quick filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item(key = "sort_indicator") {
                FilterChip(
                    selected = true,
                    onClick = { sortMenuExpanded = true },
                    label = { Text("Sorted: ${currentSort.label}") },
                    trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            item(key = "filter_list") {
                Box {
                    val activeListName = lists.firstOrNull { it.id == filterListId }?.name
                    FilterChip(
                        selected = filterListId != null,
                        onClick = { listFilterMenu = true },
                        label = { Text(activeListName ?: "List") },
                        trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    DropdownMenu(expanded = listFilterMenu, onDismissRequest = { listFilterMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("All Lists") },
                            onClick = { filterListId = null; listFilterMenu = false }
                        )
                        lists.forEach { l ->
                            DropdownMenuItem(
                                text = { Text(l.name) },
                                onClick = { filterListId = l.id; listFilterMenu = false }
                            )
                        }
                    }
                }
            }

            item(key = "filter_cat") {
                Box {
                    val activeCatName = categories.firstOrNull { it.id == filterCategoryId }?.name
                    FilterChip(
                        selected = filterCategoryId != null,
                        onClick = { catFilterMenu = true },
                        label = { Text(activeCatName ?: "Category") },
                        trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    DropdownMenu(expanded = catFilterMenu, onDismissRequest = { catFilterMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("All Categories") },
                            onClick = { filterCategoryId = null; catFilterMenu = false }
                        )
                        categories.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.name) },
                                onClick = { filterCategoryId = c.id; catFilterMenu = false }
                            )
                        }
                    }
                }
            }

            item(key = "filter_store") {
                Box {
                    val activeStoreName = stores.firstOrNull { it.id == filterStoreId }?.name
                    FilterChip(
                        selected = filterStoreId != null,
                        onClick = { storeFilterMenu = true },
                        label = { Text(activeStoreName ?: "Store") },
                        trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    DropdownMenu(expanded = storeFilterMenu, onDismissRequest = { storeFilterMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("All Stores") },
                            onClick = { filterStoreId = null; storeFilterMenu = false }
                        )
                        stores.forEach { s ->
                            DropdownMenuItem(
                                leadingIcon = { StoreAvatar(store = s, size = 20.dp) },
                                text = { Text(s.name) },
                                onClick = { filterStoreId = s.id; storeFilterMenu = false }
                            )
                        }
                    }
                }
            }

            if (filterListId != null || filterCategoryId != null || filterStoreId != null) {
                item(key = "clear_filters") {
                    FilterChip(
                        selected = false,
                        onClick = {
                            filterListId = null
                            filterCategoryId = null
                            filterStoreId = null
                        },
                        label = { Text("Reset") },
                        leadingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(15.dp)) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = if (allItems.isEmpty()) "No saved items yet" else "No items match your filters",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Every grocery item you save across all lists appears here for easy sorting and adding to a Grocery Run.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sections.forEachIndexed { idx, section ->
                    item(key = "section_${idx}_${section.title}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when {
                                section.category != null -> CategoryAvatar(
                                    category = section.category,
                                    displayPref = categoryDisplayPref,
                                    size = 28.dp
                                )
                                section.store != null -> StoreAvatar(store = section.store, size = 28.dp)
                                section.list != null -> Icon(
                                    imageVector = AppIcons.resolve(section.list.iconKey, Icons.Rounded.Home),
                                    contentDescription = null,
                                    tint = Color(section.list.colorArgb.toInt()),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${section.items.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(section.items, key = { "all_${it.item.id}" }) { enriched ->
                        SavedItemRowCard(
                            enriched = enriched,
                            categoryDisplayPref = categoryDisplayPref,
                            showCategoryBadge = currentSort != ItemSortOption.BY_CATEGORY,
                            showListBadge = currentSort != ItemSortOption.BY_LIST,
                            compact = compactCards,
                            onClick = { onEditItem(enriched.item) },
                            onToggleCart = { onToggleItemInCart(enriched.item) },
                            onZoomPhoto = onZoomPhoto
                        )
                    }
                }
            }
        }
    }
}
