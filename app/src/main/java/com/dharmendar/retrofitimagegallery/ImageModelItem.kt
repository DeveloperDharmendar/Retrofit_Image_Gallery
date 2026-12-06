package com.dharmendar.retrofitimagegallery

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//import com.google.gson.annotations.SerializedName

@Serializable
data class ImageModel(
    val author: String,
    @SerialName("download_url") val downloadUrl: String,
//    @SerializedName("download_url") val downloadUrl: String,
    val height: Int,
    val id: String,
    val url: String,
    val width: Int
)