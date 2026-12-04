package com.librecart.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryListDao {
    @Query("SELECT * FROM grocery_lists ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAll(): Flow<List<GroceryListEntity>>

    @Query("SELECT * FROM grocery_lists ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAll(): List<GroceryListEntity>

    @Query("SELECT COUNT(*) FROM grocery_lists")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: GroceryListEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<GroceryListEntity>)

    @Update
    suspend fun update(entity: GroceryListEntity)

    @Delete
    suspend fun delete(entity: GroceryListEntity)

    @Query("DELETE FROM grocery_lists")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name COLLATE NOCASE ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CategoryEntity>)

    @Update
    suspend fun update(entity: CategoryEntity)

    @Delete
    suspend fun delete(entity: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores ORDER BY sortOrder ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM stores ORDER BY sortOrder ASC, name COLLATE NOCASE ASC")
    suspend fun getAll(): List<StoreEntity>

    @Query("SELECT COUNT(*) FROM stores")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StoreEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<StoreEntity>)

    @Update
    suspend fun update(entity: StoreEntity)

    @Delete
    suspend fun delete(entity: StoreEntity)

    @Query("DELETE FROM stores")
    suspend fun deleteAll()
}

@Dao
interface GroceryItemDao {
    @Query("SELECT * FROM grocery_items ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<GroceryItemEntity>>

    @Query("SELECT * FROM grocery_items ORDER BY createdAt ASC")
    suspend fun getAll(): List<GroceryItemEntity>

    @Query("SELECT * FROM grocery_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): GroceryItemEntity?

    @Query("SELECT id FROM grocery_items WHERE listId = :listId")
    suspend fun getIdsByListId(listId: Long): List<Long>

    @Query("UPDATE grocery_items SET listId = :listId WHERE id IN (:itemIds)")
    suspend fun assignListToItems(itemIds: List<Long>, listId: Long)

    @Query("SELECT id FROM grocery_items WHERE categoryId = :categoryId")
    suspend fun getIdsByCategoryId(categoryId: Long): List<Long>

    @Query("UPDATE grocery_items SET categoryId = :categoryId WHERE id IN (:itemIds)")
    suspend fun assignCategoryToItems(itemIds: List<Long>, categoryId: Long)

    @Query("SELECT id FROM grocery_items WHERE storeId = :storeId")
    suspend fun getIdsByStoreId(storeId: Long): List<Long>

    @Query("UPDATE grocery_items SET storeId = :storeId WHERE id IN (:itemIds)")
    suspend fun assignStoreToItems(itemIds: List<Long>, storeId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: GroceryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<GroceryItemEntity>)

    @Update
    suspend fun update(entity: GroceryItemEntity)

    @Delete
    suspend fun delete(entity: GroceryItemEntity)

    @Query("DELETE FROM grocery_items")
    suspend fun deleteAll()
}

@Dao
interface CartItemDao {
    @Query("SELECT * FROM cart_items ORDER BY isChecked ASC, addedAt DESC")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items ORDER BY addedAt ASC")
    suspend fun getAll(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CartItemEntity?

    @Query("SELECT * FROM cart_items WHERE isChecked = 1 ORDER BY addedAt ASC")
    suspend fun getChecked(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getByItemId(itemId: Long): CartItemEntity?

    @Query("SELECT id FROM cart_items WHERE overrideStoreId = :storeId")
    suspend fun getIdsByOverrideStoreId(storeId: Long): List<Long>

    @Query("UPDATE cart_items SET overrideStoreId = :storeId WHERE id IN (:cartIds)")
    suspend fun assignOverrideStore(cartIds: List<Long>, storeId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CartItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CartItemEntity>)

    @Update
    suspend fun update(entity: CartItemEntity)

    @Delete
    suspend fun delete(entity: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE itemId = :itemId")
    suspend fun deleteByItemId(itemId: Long)

    @Query("DELETE FROM cart_items WHERE isChecked = 1")
    suspend fun clearChecked()

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}
