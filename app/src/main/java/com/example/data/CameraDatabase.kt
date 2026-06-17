package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CameraMediaDao {
    @Query("SELECT * FROM camera_media ORDER BY timestamp DESC")
    fun getAllMedia(): Flow<List<CameraMedia>>

    @Query("SELECT * FROM camera_media WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<CameraMedia>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: CameraMedia): Long

    @Update
    suspend fun updateMedia(media: CameraMedia)

    @Query("UPDATE camera_media SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFav: Boolean)

    @Delete
    suspend fun deleteMedia(media: CameraMedia)

    @Query("DELETE FROM camera_media WHERE id = :id")
    suspend fun deleteMediaById(id: Int)
}

@Database(entities = [CameraMedia::class], version = 1, exportSchema = false)
abstract class CameraDatabase : RoomDatabase() {
    abstract fun cameraMediaDao(): CameraMediaDao

    companion object {
        @Volatile
        private var INSTANCE: CameraDatabase? = null

        fun getDatabase(context: Context): CameraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CameraDatabase::class.java,
                    "camera_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
