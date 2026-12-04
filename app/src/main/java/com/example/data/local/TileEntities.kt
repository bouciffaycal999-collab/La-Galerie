package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class FilterCategory(val label: String) {
    DIMENSION("Dimension"),
    COLOR("Color"),
    FACTORY("Factory"),
    FINITION("Finition")
}

@Entity(tableName = "filter_attributes")
data class FilterAttributeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: FilterCategory,
    val name: String,
    val colorHex: Long? = null,
    val aspectWidth: Float? = null,
    val aspectHeight: Float? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tile_models")
data class TileModelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dimension: String,
    val color: String,
    val factory: String,
    val finition: String,
    val finitions: List<String> = emptyList(),
    val croppedTilePath: String,
    val aspectRatio: Float = 1f,
    val zIndexOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun effectiveFinitions(): List<String> =
        if (finitions.isNotEmpty()) finitions else listOfNotNull(finition.takeIf { it.isNotBlank() })
}

@Entity(
    tableName = "tile_album_photos",
    foreignKeys = [
        ForeignKey(
            entity = TileModelEntity::class,
            parentColumns = ["id"],
            childColumns = ["tileModelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tileModelId")]
)
data class TileAlbumPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tileModelId: Long,
    val imagePath: String,
    val caption: String = "",
    val isCroppedSample: Boolean = false,
    val zIndexOrder: Int = 0,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class TileModelWithAlbum(
    @Embedded val model: TileModelEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "tileModelId"
    )
    val albumPhotos: List<TileAlbumPhotoEntity>
)
