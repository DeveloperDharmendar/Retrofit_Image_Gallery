package com.dharmendar.retrofitimagegallery

import retrofit2.http.GET

interface ApiService {
    @GET("v2/list")
    suspend fun getImages(): List<ImageModel>
}