package com.example.yamasofttask.data.remote

import com.google.gson.annotations.SerializedName

data class DiscoverResponse(
    @SerializedName("pois") val pois: List<PoiDto>
)

data class PoiDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String = "",
    @SerializedName("url") val url: String? = null,
    @SerializedName("rating") val rating: Double? = null,
    @SerializedName("primary_category_display_name") val primaryCategoryDisplayName: String? = null,
    @SerializedName("v_320x320_url") val v320Url: String? = null,
    @SerializedName("large_image_url") val largeImageUrl: String? = null,
    @SerializedName("loc") val loc: List<Double>? = null
)
