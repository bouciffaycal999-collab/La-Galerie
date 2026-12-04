package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TileCatalogDao {
    @Query("SELECT * FROM filter_attributes ORDER BY category ASC, createdAt DESC")
    fun observeAllAttributes(): Flow<List<FilterAttributeEntity>>

    @Query("SELECT * FROM filter_attributes WHERE category = :category ORDER BY name COLLATE NOCASE ASC")
    fun observeAttributesByCategory(category: FilterCategory): Flow<List<FilterAttributeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttribute(attribute: FilterAttributeEntity): Long

    @Query("SELECT COUNT(*) FROM filter_attributes WHERE category = :category AND LOWER(TRIM(name)) = LOWER(TRIM(:name))")
    suspend fun countAttributeByName(category: FilterCategory, name: String): Int

    @Query("DELETE FROM filter_attributes WHERE id = :id")
    suspend fun deleteAttributeById(id: Long)

    @Transaction
    @Query("SELECT * FROM tile_models ORDER BY zIndexOrder DESC, createdAt DESC")
    fun observeAllTileModelsWithAlbums(): Flow<List<TileModelWithAlbum>>

    @Transaction
    @Query("SELECT * FROM tile_models WHERE id = :modelId LIMIT 1")
    fun observeTileModelWithAlbum(modelId: Long): Flow<TileModelWithAlbum?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTileModel(model: TileModelEntity): Long

    @Update
    suspend fun updateTileModel(model: TileModelEntity)

    @Query("UPDATE tile_models SET zIndexOrder = :zIndexOrder WHERE id = :modelId")
    suspend fun updateTileZIndex(modelId: Long, zIndexOrder: Int)

    @Query("DELETE FROM tile_models WHERE id = :modelId")
    suspend fun deleteTileModelById(modelId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbumPhoto(photo: TileAlbumPhotoEntity): Long

    @Query("SELECT * FROM tile_album_photos WHERE tileModelId = :modelId ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAlbumPhotosForModel(modelId: Long): List<TileAlbumPhotoEntity>

    @Query("DELETE FROM tile_album_photos WHERE id = :photoId")
    suspend fun deleteAlbumPhotoById(photoId: Long)
}
