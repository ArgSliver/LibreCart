package com.librecart.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.prefs.CategoryDisplayPreference
import com.librecart.app.data.repository.EnrichedGroceryItem
import com.librecart.app.ui.components.CategoryAvatar
import com.librecart.app.ui.components.CategoryPill
import com.librecart.app.ui.components.LocalPhotoImage
import com.librecart.app.ui.components.StorePill
import com.librecart.app.ui.icons.AppIcons
import java.io.File

@Composable
fun ListsScreen(
    lists: List<GroceryListEntity>,
    selectedListId: Long?,
    allItems: List<EnrichedGroceryItem>,
    categoryDisplayPref: CategoryDisplayPreference,
    groupByCategory: Boolean,
    compactCards: Boolean,
    onSelectList: (Long) -> Unit,
    onAddList: () -> Unit,
    onEditList: (GroceryListEntity) -> Unit,
    onAddAllToRun: (GroceryListEntity) -> Unit,
    onToggleGroupByCategory: (Boolean) -> Unit,
    onEditItem: (GroceryItemEntity) -> Unit,
    onDeleteItem: (GroceryItemEntity) -> Unit,
    onToggleItemInCart: (GroceryItemEntity) -> Unit,
    onZoomPhoto: (path: String, title: String, subtitle: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val activeList = remember(lists, selectedListId) {
        lists.firstOrNull { it.id == selectedListId } ?: lists.firstOrNull()
    }

    val itemCountsByList = remember(allItems) {
        allItems.groupingBy { it.item.listId }.eachCount()
    }

    val listItems = remember(allItems, activeList, searchQuery) {
        val base = if (activeList != null) {
            allItems.filter { it.item.listId == activeList.id }
        } else {
            emptyList()
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.item.name.lowercase().contains(q) ||
                it.item.brandOrNote.lowercase().contains(q) ||
                (it.category?.name?.lowercase()?.contains(q) == true) ||
                (it.store?.name?.lowercase()?.contains(q) == true)
        }
    }

    val groupedByCategory: List<Pair<CategoryEntity?, List<EnrichedGroceryItem>>> = remember(listItems, groupByCategory) {
        if (!groupByCategory) {
            listOf(null to listItems.sortedBy { it.item.name.lowercase() })
        } else {
            listItems.groupBy { it.category }
                .entries
                .sortedWith(compareBy<Map.Entry<CategoryEntity?, List<EnrichedGroceryItem>>>(
                    { it.key == null },
                    { it.key?.sortOrder ?: Int.MAX_VALUE },
                    { it.key?.name?.lowercase() ?: "zzz" }
                ))
                .map { it.key to it.value.sortedBy { e -> e.item.name.lowercase() } }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Horizontal multi-list selector strip with customizable icons
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(lists, key = { it.id }) { list ->
                val isSelected = activeList?.id == list.id
                val listColor = Color(list.colorArgb.toInt())
                val count = itemCountsByList[list.id] ?: 0
                Surface(
                    onClick = { onSelectList(list.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) listColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    val contentTint = if (isSelected) {
                        if (listColor.luminance() > 0.55f) Color.Black else Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.resolve(list.iconKey, Icons.Rounded.Home),
                            contentDescription = list.name,
                            tint = if (isSelected) contentTint else listColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = list.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = contentTint,
                            maxLines = 1
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) contentTint.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = contentTint,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            item(key = "add_list_btn") {
                Surface(
                    onClick = onAddList,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "New List",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "New List",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (activeList == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("No grocery lists yet", style = MaterialTheme.typography.titleMedium)
                    FilledTonalButton(onClick = onAddList) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Create Your First List")
                    }
                }
            }
            return@Column
        }

        // Active List controls bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ${activeList.name}...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            FilledTonalIconButton(onClick = { onEditList(activeList) }) {
                Icon(Icons.Rounded.Edit, contentDescription = "Customize list")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilterChip(
                selected = groupByCategory,
                onClick = { onToggleGroupByCategory(!groupByCategory) },
                label = { Text("Group by Category") },
                leadingIcon = {
                    Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )

            if (listItems.isNotEmpty()) {
                FilledTonalButton(
                    onClick = { onAddAllToRun(activeList) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add All to Run", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (listItems.isEmpty()) {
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
                        imageVector = AppIcons.resolve(activeList.iconKey, Icons.Rounded.Home),
                        contentDescription = null,
                        tint = Color(activeList.colorArgb.toInt()).copy(alpha = 0.65f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) "No matching items" else "${activeList.name} is empty",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Tap + below to add items with photos, categories, and stores.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groupedByCategory.forEach { (category, groupItems) ->
                    if (groupByCategory) {
                        item(key = "cat_header_${category?.id ?: -1}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (category != null) {
                                    CategoryAvatar(
                                        category = category,
                                        displayPref = categoryDisplayPref,
                                        size = 30.dp
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Category,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = category?.name ?: "Uncategorized",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${groupItems.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    items(groupItems, key = { it.item.id }) { enriched ->
                        SwipeableSavedItemRow(
                            enriched = enriched,
                            categoryDisplayPref = categoryDisplayPref,
                            showCategoryBadge = !groupByCategory,
                            showListBadge = false,
                            compact = compactCards,
                            onEdit = { onEditItem(enriched.item) },
                            onDelete = { onDeleteItem(enriched.item) },
                            onToggleCart = { onToggleItemInCart(enriched.item) },
                            onZoomPhoto = onZoomPhoto
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableSavedItemRow(
    enriched: EnrichedGroceryItem,
    categoryDisplayPref: CategoryDisplayPreference,
    showCategoryBadge: Boolean,
    showListBadge: Boolean,
    compact: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleCart: () -> Unit,
    onZoomPhoto: (path: String, title: String, subtitle: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnEdit by rememberUpdatedState(onEdit)
    val currentOnDelete by rememberUpdatedState(onDelete)

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { target ->
            when (target) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    // Swipe from left -> open Edit dialog and snap card back
                    currentOnEdit()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    // Swipe from right -> delete item (shows Undo snackbar)
                    currentOnDelete()
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.fillMaxWidth(),
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isEdit = direction == SwipeToDismissBoxValue.StartToEnd
            val isDelete = direction == SwipeToDismissBoxValue.EndToStart

            val bgColor = when {
                isEdit -> MaterialTheme.colorScheme.primaryContainer
                isDelete -> MaterialTheme.colorScheme.errorContainer
                else -> Color.Transparent
            }
            val contentColor = when {
                isEdit -> MaterialTheme.colorScheme.onPrimaryContainer
                isDelete -> MaterialTheme.colorScheme.onErrorContainer
                else -> Color.Transparent
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isEdit) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (isEdit) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit item",
                            tint = contentColor
                        )
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor
                        )
                    }
                } else if (isDelete) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Delete",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor
                        )
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete item",
                            tint = contentColor
                        )
                    }
                }
            }
        }
    ) {
        SavedItemRowCard(
            enriched = enriched,
            categoryDisplayPref = categoryDisplayPref,
            showCategoryBadge = showCategoryBadge,
            showListBadge = showListBadge,
            compact = compact,
            onClick = onEdit,
            onToggleCart = onToggleCart,
            onZoomPhoto = onZoomPhoto
        )
    }
}

@Composable
fun SavedItemRowCard(
    enriched: EnrichedGroceryItem,
    categoryDisplayPref: CategoryDisplayPreference,
    showCategoryBadge: Boolean,
    showListBadge: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    onToggleCart: () -> Unit,
    onZoomPhoto: (path: String, title: String, subtitle: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val item = enriched.item
    val hasPhoto = !item.photoPath.isNullOrBlank() && File(item.photoPath).exists()
    val inCart = enriched.isInCart

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (inCart) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (hasPhoto) {
                LocalPhotoImage(
                    path = item.photoPath!!,
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(if (compact) 44.dp else 54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .clickable {
                            onZoomPhoto(item.photoPath, item.name, item.brandOrNote.ifBlank { enriched.store?.name })
                        }
                )
            } else if (enriched.category != null) {
                CategoryAvatar(
                    category = enriched.category,
                    displayPref = categoryDisplayPref,
                    size = if (compact) 38.dp else 44.dp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    val qtyText = buildString {
                        if (item.defaultQuantity > 1 || item.unit.isNotBlank()) {
                            append(item.defaultQuantity)
                            if (item.unit.isNotBlank()) append(" ${item.unit}")
                        }
                    }
                    if (qtyText.isNotBlank()) {
                        Text(
                            text = "($qtyText)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (item.brandOrNote.isNotBlank()) {
                    Text(
                        text = item.brandOrNote,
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
                    if (showListBadge && enriched.list != null) {
                        val listColor = Color(enriched.list.colorArgb.toInt())
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = listColor.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.resolve(enriched.list.iconKey, Icons.Rounded.Home),
                                    contentDescription = null,
                                    tint = listColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = enriched.list.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (showCategoryBadge && enriched.category != null) {
                        CategoryPill(
                            category = enriched.category,
                            displayPref = categoryDisplayPref
                        )
                    }
                    if (enriched.store != null) {
                        StorePill(store = enriched.store)
                    }
                }
            }

            Surface(
                onClick = onToggleCart,
                shape = RoundedCornerShape(12.dp),
                color = if (inCart) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = if (inCart) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (inCart) Icons.Rounded.ShoppingCartCheckout else Icons.Rounded.AddShoppingCart,
                        contentDescription = if (inCart) "Remove from Grocery Run" else "Add to Grocery Run",
                        tint = if (inCart) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (inCart) "In Run" else "Run",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (inCart) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
