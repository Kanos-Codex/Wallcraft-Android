package com.example.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "wallpaper_history")
data class WallpaperHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val mediaType: String, // "IMAGE", "GIF", "VIDEO"
    val uriString: String,
    val targetScreen: String, // "HOME_SCREEN", "LOCK_SCREEN", "BOTH"
    val appliedAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Dao
interface WallpaperHistoryDao {
    @Query("SELECT * FROM wallpaper_history ORDER BY appliedAt DESC")
    fun getAllHistory(): Flow<List<WallpaperHistoryEntity>>

    @Query("SELECT * FROM wallpaper_history WHERE isFavorite = 1 ORDER BY appliedAt DESC")
    fun getFavorites(): Flow<List<WallpaperHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WallpaperHistoryEntity): Long

    @Update
    suspend fun update(item: WallpaperHistoryEntity)

    @Query("DELETE FROM wallpaper_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM wallpaper_history")
    suspend fun clearAll()
}

@Database(entities = [WallpaperHistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wallpaperHistoryDao(): WallpaperHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wallcraft_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
