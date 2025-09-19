package com.example.yamasofttask.data.remote

import com.google.gson.annotations.SerializedName

data class DiscoverResponse(
    @SerializedName("pois") val pois: List<PoiDto>
)

data class PoiDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String,
    @SerializedName("primary_category_display_name") val primaryCategory: String?,
    @SerializedName("rating") val rating: Int?,
    @SerializedName("v_320x320_url") val imageUrl: String?,
    @SerializedName("loc") val loc: List<Double> // [lon, lat]
)
