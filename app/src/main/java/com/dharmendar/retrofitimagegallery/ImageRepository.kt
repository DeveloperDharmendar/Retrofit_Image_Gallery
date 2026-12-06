package com.dharmendar.retrofitimagegallery

class ImageRepository {
    suspend fun getImages(): List<ImageModel>{
        return RetrofitInstance.api.getImages()
    }
}