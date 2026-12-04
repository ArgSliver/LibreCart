package com.librecart.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.CategoryDisplayPreference
import com.librecart.app.data.repository.EnrichedGroceryItem
import com.librecart.app.ui.components.CategoryAvatar
import com.librecart.app.ui.components.StoreAvatar
import com.librecart.app.ui.components.shouldShowCategoryPhoto
import java.io.File

enum class OrganizeTab { CATEGORIES, STORES }

@Composable
fun OrganizeScreen(
    activeTab: OrganizeTab,
    onTabChange: (OrganizeTab) -> Unit,
    categories: List<CategoryEntity>,
    stores: List<StoreEntity>,
    allItems: List<EnrichedGroceryItem>,
    categoryDisplayPref: CategoryDisplayPreference,
    onEditCategory: (CategoryEntity) -> Unit,
    onEditStore: (StoreEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemCountByCategory = remember(allItems) {
        allItems.groupingBy { it.item.categoryId }.eachCount()
    }
    val itemCountByStore = remember(allItems) {
        allItems.groupingBy { it.item.storeId }.eachCount()
    }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = activeTab == OrganizeTab.CATEGORIES,
                onClick = { onTabChange(OrganizeTab.CATEGORIES) },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                icon = { Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
                Text("Categories (${categories.size})")
            }
            SegmentedButton(
                selected = activeTab == OrganizeTab.STORES,
                onClick = { onTabChange(OrganizeTab.STORES) },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                icon = { Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
                Text("Stores (${stores.size})")
            }
        }

        when (activeTab) {
            OrganizeTab.CATEGORIES -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "cat_hint") {
                        Text(
                            text = "Tap any category to customize its color, icon, or switch it to a photo. Tap + to create your own.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    items(categories, key = { it.id }) { category ->
                        val count = itemCountByCategory[category.id] ?: 0
                        val showingPhoto = shouldShowCategoryPhoto(category, categoryDisplayPref)
                        Card(
                            onClick = { onEditCategory(category) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CategoryAvatar(
                                    category = category,
                                    displayPref = categoryDisplayPref,
                                    size = 44.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$count ${if (count == 1) "item" else "items"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surface
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (showingPhoto) Icons.Rounded.Photo else Icons.Rounded.ColorLens,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = if (showingPhoto) "Photo" else "Color",
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        if (category.isBuiltIn) {
                                            Text(
                                                text = "Built-in",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                            )
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit category",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            OrganizeTab.STORES -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "store_hint") {
                        Text(
                            text = "Rename built-in stores, add hometown stores, pick brand colors, or upload custom store logos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    items(stores, key = { it.id }) { store ->
                        val count = itemCountByStore[store.id] ?: 0
                        val hasLogo = !store.logoPath.isNullOrBlank() && File(store.logoPath).exists()
                        Card(
                            onClick = { onEditStore(store) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StoreAvatar(store = store, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = store.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$count ${if (count == 1) "item" else "items"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (hasLogo) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.surface
                                            ) {
                                                Text(
                                                    text = "Custom Logo",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit store",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
