package com.example.yamasofttask.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface RoadtrippersApi {
    @GET("api/v2/pois/discover")
    suspend fun discover(
        @Query("sw_corner") swCorner: String,
        @Query("ne_corner") neCorner: String,
        @Query("page_size") pageSize: Int = 50
    ): DiscoverResponse
}
