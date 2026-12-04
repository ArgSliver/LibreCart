package com.librecart.app.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.prefs.CategoryDisplayPreference
import com.librecart.app.data.storage.PhotoBucket
import com.librecart.app.data.storage.PhotoStorage
import com.librecart.app.ui.icons.AppIcons
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun LocalPhotoImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val request = remember(path) {
        ImageRequest.Builder(context)
            .data(File(path))
            .crossfade(false) // Zero extra animation overhead for battery optimization
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

fun shouldShowCategoryPhoto(
    category: CategoryEntity,
    pref: CategoryDisplayPreference
): Boolean {
    val hasPhoto = !category.photoPath.isNullOrBlank() && File(category.photoPath).exists()
    if (!hasPhoto) return false
    return when (pref) {
        CategoryDisplayPreference.ALWAYS_COLOR -> false
        CategoryDisplayPreference.PREFER_PHOTO -> true
        CategoryDisplayPreference.PER_CATEGORY -> category.displayMode == CategoryEntity.DISPLAY_PHOTO
    }
}

@Composable
fun CategoryAvatar(
    category: CategoryEntity,
    displayPref: CategoryDisplayPreference,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val color = Color(category.colorArgb.toInt())
    if (shouldShowCategoryPhoto(category, displayPref)) {
        LocalPhotoImage(
            path = category.photoPath!!,
            contentDescription = category.name,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
                .border(1.5.dp, color, RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AppIcons.resolve(category.iconKey),
                contentDescription = category.name,
                tint = if (color.luminance() > 0.55f) Color.Black else Color.White,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@Composable
fun CategoryPill(
    category: CategoryEntity,
    displayPref: CategoryDisplayPreference,
    modifier: Modifier = Modifier
) {
    val color = Color(category.colorArgb.toInt())
    val showPhoto = shouldShowCategoryPhoto(category, displayPref)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.16f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showPhoto) {
                LocalPhotoImage(
                    path = category.photoPath!!,
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StoreAvatar(
    store: StoreEntity?,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    if (store == null) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = "Any Store",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.58f)
            )
        }
        return
    }

    val color = Color(store.colorArgb.toInt())
    val hasLogo = !store.logoPath.isNullOrBlank() && File(store.logoPath).exists()
    if (hasLogo) {
        LocalPhotoImage(
            path = store.logoPath!!,
            contentDescription = store.name,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AppIcons.resolve(store.iconKey, Icons.Rounded.Storefront),
                contentDescription = store.name,
                tint = if (color.luminance() > 0.55f) Color.Black else Color.White,
                modifier = Modifier.size(size * 0.58f)
            )
        }
    }
}

@Composable
fun StorePill(
    store: StoreEntity,
    modifier: Modifier = Modifier
) {
    val color = Color(store.colorArgb.toInt())
    val hasLogo = !store.logoPath.isNullOrBlank() && File(store.logoPath).exists()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (hasLogo) {
                LocalPhotoImage(
                    path = store.logoPath!!,
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = AppIcons.resolve(store.iconKey, Icons.Rounded.Storefront),
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = store.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PhotoPickerSection(
    label: String,
    currentPhotoPath: String?,
    bucket: PhotoBucket,
    photoStorage: PhotoStorage,
    onPhotoChanged: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = photoStorage.importPhoto(uri, bucket)
                if (saved != null) onPhotoChanged(saved)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        val tempFile = pendingCameraFile
        if (success && uri != null) {
            scope.launch {
                val saved = photoStorage.importPhoto(uri, bucket)
                tempFile?.delete()
                if (saved != null) onPhotoChanged(saved)
            }
        } else {
            tempFile?.delete()
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!currentPhotoPath.isNullOrBlank() && File(currentPhotoPath).exists()) {
                Box {
                    LocalPhotoImage(
                        path = currentPhotoPath,
                        contentDescription = label,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    )
                    IconButton(
                        onClick = { onPhotoChanged(null) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Remove photo",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            val (uri, file) = photoStorage.createTempCameraUri()
                            pendingCameraUri = uri
                            pendingCameraFile = file
                            cameraLauncher.launch(uri)
                        }
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery")
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenPhotoDialog(
    photoPath: String,
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable(onClick = onDismiss)
        ) {
            LocalPhotoImage(
                path = photoPath,
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
