package com.librecart.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.storage.PhotoBucket
import com.librecart.app.data.storage.PhotoStorage
import com.librecart.app.ui.icons.AppIcons
import com.librecart.app.ui.icons.IconChoice

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconPickerGrid(
    icons: List<IconChoice>,
    selectedKey: String,
    accentColor: Color,
    onSelect: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        icons.forEach { choice ->
            val selected = choice.key == selectedKey
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) accentColor.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    )
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) accentColor else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(choice.key) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = choice.icon,
                    contentDescription = choice.label,
                    tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun ListEditorDialog(
    initial: GroceryListEntity? = null,
    onDismiss: () -> Unit,
    onSave: (GroceryListEntity) -> Unit,
    onDelete: ((GroceryListEntity) -> Unit)? = null
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var iconKey by remember { mutableStateOf(initial?.iconKey ?: "home") }
    var colorArgb by remember { mutableLongStateOf(initial?.colorArgb ?: 0xFF2E7D32L) }
    var showWheel by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Grocery List" else "Edit Grocery List") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("List name (e.g., Home, Travel, Party)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("List Icon", style = MaterialTheme.typography.labelLarge)
                IconPickerGrid(
                    icons = AppIcons.listIcons,
                    selectedKey = iconKey,
                    accentColor = Color(colorArgb.toInt()),
                    onSelect = { iconKey = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("List Color", style = MaterialTheme.typography.labelLarge)
                    TextButton(onClick = { showWheel = !showWheel }) {
                        Icon(Icons.Rounded.ColorLens, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (showWheel) "Hide Wheel" else "Color Wheel")
                    }
                }
                ColorSwatchPicker(
                    selectedColorArgb = colorArgb,
                    onColorSelected = { colorArgb = it },
                    showColorWheel = showWheel
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.trim().isNotEmpty(),
                onClick = {
                    onSave(
                        (initial ?: GroceryListEntity(name = "")).copy(
                            name = name.trim(),
                            iconKey = iconKey,
                            colorArgb = colorArgb
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (initial != null && onDelete != null) {
                    TextButton(onClick = { onDelete(initial) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
fun CategoryEditorDialog(
    initial: CategoryEntity? = null,
    photoStorage: PhotoStorage,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity, String?) -> Unit,
    onDelete: ((CategoryEntity) -> Unit)? = null
) {
    val originalPhoto = initial?.photoPath
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var colorArgb by remember { mutableLongStateOf(initial?.colorArgb ?: 0xFF2E7D32L) }
    var iconKey by remember { mutableStateOf(initial?.iconKey ?: "eco") }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }
    var displayMode by remember { mutableStateOf(initial?.displayMode ?: CategoryEntity.DISPLAY_COLOR) }
    var showWheel by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Category" else "Edit Category") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category Style", style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = displayMode == CategoryEntity.DISPLAY_COLOR,
                        onClick = { displayMode = CategoryEntity.DISPLAY_COLOR },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        icon = { Icon(Icons.Rounded.ColorLens, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    ) {
                        Text("Color")
                    }
                    SegmentedButton(
                        selected = displayMode == CategoryEntity.DISPLAY_PHOTO,
                        onClick = { displayMode = CategoryEntity.DISPLAY_PHOTO },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        icon = { Icon(Icons.Rounded.Photo, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    ) {
                        Text("Photo")
                    }
                }

                if (displayMode == CategoryEntity.DISPLAY_PHOTO) {
                    PhotoPickerSection(
                        label = "Category Photo",
                        currentPhotoPath = photoPath,
                        bucket = PhotoBucket.CATEGORY,
                        photoStorage = photoStorage,
                        onPhotoChanged = { photoPath = it }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (displayMode == CategoryEntity.DISPLAY_PHOTO) "Accent Border Color" else "Category Color",
                        style = MaterialTheme.typography.labelLarge
                    )
                    TextButton(onClick = { showWheel = !showWheel }) {
                        Text(if (showWheel) "Hide Wheel" else "Color Wheel")
                    }
                }
                ColorSwatchPicker(
                    selectedColorArgb = colorArgb,
                    onColorSelected = { colorArgb = it },
                    showColorWheel = showWheel
                )

                if (displayMode == CategoryEntity.DISPLAY_COLOR) {
                    Text("Category Icon", style = MaterialTheme.typography.labelLarge)
                    IconPickerGrid(
                        icons = AppIcons.categoryIcons,
                        selectedKey = iconKey,
                        accentColor = Color(colorArgb.toInt()),
                        onSelect = { iconKey = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.trim().isNotEmpty(),
                onClick = {
                    val effectiveMode = if (displayMode == CategoryEntity.DISPLAY_PHOTO && photoPath.isNullOrBlank()) {
                        CategoryEntity.DISPLAY_COLOR
                    } else {
                        displayMode
                    }
                    onSave(
                        (initial ?: CategoryEntity(name = "")).copy(
                            name = name.trim(),
                            colorArgb = colorArgb,
                            iconKey = iconKey,
                            photoPath = photoPath,
                            displayMode = effectiveMode
                        ),
                        originalPhoto
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (initial != null && onDelete != null) {
                    TextButton(onClick = { onDelete(initial) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
fun StoreEditorDialog(
    initial: StoreEntity? = null,
    photoStorage: PhotoStorage,
    onDismiss: () -> Unit,
    onSave: (StoreEntity, String?) -> Unit,
    onDelete: ((StoreEntity) -> Unit)? = null
) {
    val originalLogo = initial?.logoPath
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var colorArgb by remember { mutableLongStateOf(initial?.colorArgb ?: 0xFF0071CEL) }
    var iconKey by remember { mutableStateOf(initial?.iconKey ?: "storefront") }
    var logoPath by remember { mutableStateOf(initial?.logoPath) }
    var showWheel by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Store" else "Edit Store") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Store name (e.g., Walmart, Hometown Market)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                PhotoPickerSection(
                    label = "Store Logo Image (Optional)",
                    currentPhotoPath = logoPath,
                    bucket = PhotoBucket.STORE_LOGO,
                    photoStorage = photoStorage,
                    onPhotoChanged = { logoPath = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Brand Color", style = MaterialTheme.typography.labelLarge)
                    TextButton(onClick = { showWheel = !showWheel }) {
                        Text(if (showWheel) "Hide Wheel" else "Color Wheel")
                    }
                }
                ColorSwatchPicker(
                    selectedColorArgb = colorArgb,
                    onColorSelected = { colorArgb = it },
                    showColorWheel = showWheel
                )

                Text("Fallback Store Icon", style = MaterialTheme.typography.labelLarge)
                IconPickerGrid(
                    icons = AppIcons.storeIcons,
                    selectedKey = iconKey,
                    accentColor = Color(colorArgb.toInt()),
                    onSelect = { iconKey = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.trim().isNotEmpty(),
                onClick = {
                    onSave(
                        (initial ?: StoreEntity(name = "")).copy(
                            name = name.trim(),
                            colorArgb = colorArgb,
                            iconKey = iconKey,
                            logoPath = logoPath
                        ),
                        originalLogo
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (initial != null && onDelete != null) {
                    TextButton(onClick = { onDelete(initial) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
fun ItemEditorDialog(
    initial: GroceryItemEntity? = null,
    defaultListId: Long? = null,
    lists: List<GroceryListEntity>,
    categories: List<CategoryEntity>,
    stores: List<StoreEntity>,
    photoStorage: PhotoStorage,
    onDismiss: () -> Unit,
    onSave: (GroceryItemEntity, String?, Boolean) -> Unit,
    onDelete: ((GroceryItemEntity) -> Unit)? = null
) {
    val originalPhoto = initial?.photoPath
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var brandOrNote by remember { mutableStateOf(initial?.brandOrNote ?: "") }
    var quantity by remember { mutableIntStateOf(initial?.defaultQuantity ?: 1) }
    var unit by remember { mutableStateOf(initial?.unit ?: "") }
    var selectedListId by remember { mutableStateOf(initial?.listId ?: defaultListId ?: lists.firstOrNull()?.id) }
    var selectedCategoryId by remember { mutableStateOf(initial?.categoryId) }
    var selectedStoreId by remember { mutableStateOf(initial?.storeId) }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }
    var alsoAddToCart by remember { mutableStateOf(initial == null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Grocery Item" else "Edit Item") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = brandOrNote,
                    onValueChange = { brandOrNote = it },
                    label = { Text("Brand / Size / Notes (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quantity & Unit row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = { quantity++ }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                        }
                    }
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (lb, oz, pack...)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Item Photo (Camera or Gallery)
                PhotoPickerSection(
                    label = "Item Photo (remember exact brand)",
                    currentPhotoPath = photoPath,
                    bucket = PhotoBucket.ITEM,
                    photoStorage = photoStorage,
                    onPhotoChanged = { photoPath = it }
                )

                // Grocery List Selector
                EntityDropdownField(
                    label = "Grocery List",
                    selectedLabel = lists.firstOrNull { it.id == selectedListId }?.name ?: "No List",
                    options = listOf(null to "No List") + lists.map { it.id to it.name },
                    onSelected = { selectedListId = it }
                )

                // Category Selector
                EntityDropdownField(
                    label = "Category",
                    selectedLabel = categories.firstOrNull { it.id == selectedCategoryId }?.name ?: "Uncategorized",
                    options = listOf(null to "Uncategorized") + categories.map { it.id to it.name },
                    onSelected = { selectedCategoryId = it }
                )

                // Store Selector
                EntityDropdownField(
                    label = "Store",
                    selectedLabel = stores.firstOrNull { it.id == selectedStoreId }?.name ?: "Any Store",
                    options = listOf(null to "Any Store") + stores.map { it.id to it.name },
                    onSelected = { selectedStoreId = it }
                )

                if (initial == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { alsoAddToCart = !alsoAddToCart },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = alsoAddToCart, onCheckedChange = { alsoAddToCart = it })
                        Text("Also add to current Grocery Run", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.trim().isNotEmpty(),
                onClick = {
                    onSave(
                        (initial ?: GroceryItemEntity(name = "")).copy(
                            name = name.trim(),
                            brandOrNote = brandOrNote.trim(),
                            defaultQuantity = quantity.coerceAtLeast(1),
                            unit = unit.trim(),
                            listId = selectedListId,
                            categoryId = selectedCategoryId,
                            storeId = selectedStoreId,
                            photoPath = photoPath
                        ),
                        originalPhoto,
                        alsoAddToCart
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (initial != null && onDelete != null) {
                    TextButton(onClick = { onDelete(initial) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun EntityDropdownField(
    label: String,
    selectedLabel: String,
    options: List<Pair<Long?, String>>,
    onSelected: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = selectedLabel,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { (id, title) ->
                    DropdownMenuItem(
                        text = { Text(title) },
                        onClick = {
                            onSelected(id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
