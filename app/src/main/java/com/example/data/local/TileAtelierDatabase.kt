package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class TileTypeConverters {
    @TypeConverter
    fun fromFilterCategory(value: FilterCategory): String = value.name

    @TypeConverter
    fun toFilterCategory(value: String): FilterCategory =
        enumValues<FilterCategory>().firstOrNull { it.name == value } ?: FilterCategory.DIMENSION
}

@Database(
    entities = [
        FilterAttributeEntity::class,
        TileModelEntity::class,
        TileAlbumPhotoEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(TileTypeConverters::class)
abstract class TileAtelierDatabase : RoomDatabase() {
    abstract fun tileCatalogDao(): TileCatalogDao

    companion object {
        @Volatile
        private var INSTANCE: TileAtelierDatabase? = null

        fun getInstance(context: Context): TileAtelierDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TileAtelierDatabase::class.java,
                    "tile_atelier.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
