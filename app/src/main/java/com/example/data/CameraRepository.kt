package com.example.data

import kotlinx.coroutines.flow.Flow

class CameraRepository(private val dao: CameraMediaDao) {

    val allMedia: Flow<List<CameraMedia>> = dao.getAllMedia()
    val favorites: Flow<List<CameraMedia>> = dao.getFavorites()

    suspend fun insertMedia(media: CameraMedia): Long {
        return dao.insertMedia(media)
    }

    suspend fun updateMedia(media: CameraMedia) {
        dao.updateMedia(media)
    }

    suspend fun updateFavorite(id: Int, isFav: Boolean) {
        dao.updateFavorite(id, isFav)
    }

    suspend fun deleteMedia(media: CameraMedia) {
        dao.deleteMedia(media)
    }

    suspend fun deleteMediaById(id: Int) {
        dao.deleteMediaById(id)
    }
}
