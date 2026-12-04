package com.librecart.app.data.backup

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.room.withTransaction
import com.librecart.app.data.db.CartItemEntity
import com.librecart.app.data.db.LibreCartDatabase
import com.librecart.app.data.db.CategoryEntity
import com.librecart.app.data.db.GroceryItemEntity
import com.librecart.app.data.db.GroceryListEntity
import com.librecart.app.data.db.StoreEntity
import com.librecart.app.data.storage.PhotoBucket
import com.librecart.app.data.storage.PhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class BackupManager(
    private val context: Context,
    private val db: LibreCartDatabase,
    private val photoStorage: PhotoStorage
) {
    suspend fun exportToUri(uri: Uri, includePhotos: Boolean = true): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val lists = db.groceryListDao().getAll()
            val categories = db.categoryDao().getAll()
            val stores = db.storeDao().getAll()
            val items = db.groceryItemDao().getAll()
            val cart = db.cartItemDao().getAll()

            val root = JSONObject().apply {
                put("format", "librecart_backup")
                put("version", 1)
                put("exportedAt", System.currentTimeMillis())

                put("lists", JSONArray().apply {
                    lists.forEach { l ->
                        put(JSONObject().apply {
                            put("id", l.id)
                            put("name", l.name)
                            put("iconKey", l.iconKey)
                            put("colorArgb", l.colorArgb)
                            put("sortOrder", l.sortOrder)
                            put("createdAt", l.createdAt)
                        })
                    }
                })

                put("categories", JSONArray().apply {
                    categories.forEach { c ->
                        put(JSONObject().apply {
                            put("id", c.id)
                            put("name", c.name)
                            put("colorArgb", c.colorArgb)
                            put("iconKey", c.iconKey)
                            put("displayMode", c.displayMode)
                            put("isBuiltIn", c.isBuiltIn)
                            put("sortOrder", c.sortOrder)
                            put("createdAt", c.createdAt)
                            if (includePhotos) encodePhoto(c.photoPath)?.let { put("photoBase64", it) }
                        })
                    }
                })

                put("stores", JSONArray().apply {
                    stores.forEach { s ->
                        put(JSONObject().apply {
                            put("id", s.id)
                            put("name", s.name)
                            put("colorArgb", s.colorArgb)
                            put("iconKey", s.iconKey)
                            put("isBuiltIn", s.isBuiltIn)
                            put("sortOrder", s.sortOrder)
                            put("createdAt", s.createdAt)
                            if (includePhotos) encodePhoto(s.logoPath)?.let { put("logoBase64", it) }
                        })
                    }
                })

                put("items", JSONArray().apply {
                    items.forEach { i ->
                        put(JSONObject().apply {
                            put("id", i.id)
                            put("name", i.name)
                            put("brandOrNote", i.brandOrNote)
                            put("defaultQuantity", i.defaultQuantity)
                            put("unit", i.unit)
                            if (i.listId != null) put("listId", i.listId)
                            if (i.categoryId != null) put("categoryId", i.categoryId)
                            if (i.storeId != null) put("storeId", i.storeId)
                            put("createdAt", i.createdAt)
                            put("updatedAt", i.updatedAt)
                            if (includePhotos) encodePhoto(i.photoPath)?.let { put("photoBase64", it) }
                        })
                    }
                })

                put("cart", JSONArray().apply {
                    cart.forEach { c ->
                        put(JSONObject().apply {
                            put("itemId", c.itemId)
                            put("quantity", c.quantity)
                            put("unit", c.unit)
                            put("note", c.note)
                            if (c.overrideStoreId != null) put("overrideStoreId", c.overrideStoreId)
                            put("isChecked", c.isChecked)
                            put("addedAt", c.addedAt)
                            if (c.checkedAt != null) put("checkedAt", c.checkedAt)
                        })
                    }
                })
            }

            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(root.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Could not open backup destination")

            items.size
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Could not read backup file")

            val root = JSONObject(raw)
            require(root.optString("format") == "librecart_backup") { "Not a valid LibreCart backup file." }

            val listIdMap = mutableMapOf<Long, Long>()
            val catIdMap = mutableMapOf<Long, Long>()
            val storeIdMap = mutableMapOf<Long, Long>()
            val itemIdMap = mutableMapOf<Long, Long>()

            val listsJson = root.optJSONArray("lists") ?: JSONArray()
            val catsJson = root.optJSONArray("categories") ?: JSONArray()
            val storesJson = root.optJSONArray("stores") ?: JSONArray()
            val itemsJson = root.optJSONArray("items") ?: JSONArray()
            val cartJson = root.optJSONArray("cart") ?: JSONArray()

            // Restore photos before DB transaction
            val catPhotos = mutableMapOf<Int, String?>()
            for (i in 0 until catsJson.length()) {
                val b64 = catsJson.getJSONObject(i).optString("photoBase64", "")
                if (b64.isNotEmpty()) {
                    catPhotos[i] = decodePhoto(b64, PhotoBucket.CATEGORY)
                }
            }
            val storeLogos = mutableMapOf<Int, String?>()
            for (i in 0 until storesJson.length()) {
                val b64 = storesJson.getJSONObject(i).optString("logoBase64", "")
                if (b64.isNotEmpty()) {
                    storeLogos[i] = decodePhoto(b64, PhotoBucket.STORE_LOGO)
                }
            }
            val itemPhotos = mutableMapOf<Int, String?>()
            for (i in 0 until itemsJson.length()) {
                val b64 = itemsJson.getJSONObject(i).optString("photoBase64", "")
                if (b64.isNotEmpty()) {
                    itemPhotos[i] = decodePhoto(b64, PhotoBucket.ITEM)
                }
            }

            db.withTransaction {
                db.cartItemDao().clearAll()
                db.groceryItemDao().deleteAll()
                db.groceryListDao().deleteAll()
                db.categoryDao().deleteAll()
                db.storeDao().deleteAll()

                for (i in 0 until listsJson.length()) {
                    val obj = listsJson.getJSONObject(i)
                    val oldId = obj.getLong("id")
                    val newId = db.groceryListDao().insert(
                        GroceryListEntity(
                            name = obj.getString("name"),
                            iconKey = obj.optString("iconKey", "home"),
                            colorArgb = obj.optLong("colorArgb", 0xFF2E7D32L),
                            sortOrder = obj.optInt("sortOrder", i),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                    listIdMap[oldId] = newId
                }

                for (i in 0 until catsJson.length()) {
                    val obj = catsJson.getJSONObject(i)
                    val oldId = obj.getLong("id")
                    val newId = db.categoryDao().insert(
                        CategoryEntity(
                            name = obj.getString("name"),
                            colorArgb = obj.optLong("colorArgb", 0xFF2E7D32L),
                            iconKey = obj.optString("iconKey", "category"),
                            photoPath = catPhotos[i],
                            displayMode = obj.optString("displayMode", CategoryEntity.DISPLAY_COLOR),
                            isBuiltIn = obj.optBoolean("isBuiltIn", false),
                            sortOrder = obj.optInt("sortOrder", i),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                    catIdMap[oldId] = newId
                }

                for (i in 0 until storesJson.length()) {
                    val obj = storesJson.getJSONObject(i)
                    val oldId = obj.getLong("id")
                    val newId = db.storeDao().insert(
                        StoreEntity(
                            name = obj.getString("name"),
                            colorArgb = obj.optLong("colorArgb", 0xFF0071CEL),
                            iconKey = obj.optString("iconKey", "storefront"),
                            logoPath = storeLogos[i],
                            isBuiltIn = obj.optBoolean("isBuiltIn", false),
                            sortOrder = obj.optInt("sortOrder", i),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                    storeIdMap[oldId] = newId
                }

                for (i in 0 until itemsJson.length()) {
                    val obj = itemsJson.getJSONObject(i)
                    val oldId = obj.getLong("id")
                    val newId = db.groceryItemDao().insert(
                        GroceryItemEntity(
                            name = obj.getString("name"),
                            brandOrNote = obj.optString("brandOrNote", ""),
                            defaultQuantity = obj.optInt("defaultQuantity", 1),
                            unit = obj.optString("unit", ""),
                            listId = if (obj.has("listId")) listIdMap[obj.getLong("listId")] else null,
                            categoryId = if (obj.has("categoryId")) catIdMap[obj.getLong("categoryId")] else null,
                            storeId = if (obj.has("storeId")) storeIdMap[obj.getLong("storeId")] else null,
                            photoPath = itemPhotos[i],
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                    itemIdMap[oldId] = newId
                }

                for (i in 0 until cartJson.length()) {
                    val obj = cartJson.getJSONObject(i)
                    val mappedItemId = itemIdMap[obj.getLong("itemId")] ?: continue
                    db.cartItemDao().insert(
                        CartItemEntity(
                            itemId = mappedItemId,
                            quantity = obj.optInt("quantity", 1),
                            unit = obj.optString("unit", ""),
                            note = obj.optString("note", ""),
                            overrideStoreId = if (obj.has("overrideStoreId")) storeIdMap[obj.getLong("overrideStoreId")] else null,
                            isChecked = obj.optBoolean("isChecked", false),
                            addedAt = obj.optLong("addedAt", System.currentTimeMillis()),
                            checkedAt = if (obj.has("checkedAt")) obj.getLong("checkedAt") else null
                        )
                    )
                }
            }

            itemsJson.length()
        }
    }

    private fun encodePhoto(path: String?): String? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private suspend fun decodePhoto(base64: String, bucket: PhotoBucket): String? {
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            photoStorage.saveRawBytes(bytes, bucket)
        }.getOrNull()
    }
}
