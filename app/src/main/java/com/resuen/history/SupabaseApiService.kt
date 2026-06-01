package com.resuen.history

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    @POST("rest/v1/resume_history")
    suspend fun insertHistory(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body row: SupabaseRow
    ): List<SupabaseRow>

    @GET("rest/v1/resume_history")
    suspend fun getAllHistory(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "date_enhanced.desc"
    ): List<SupabaseRow>

    @DELETE("rest/v1/resume_history")
    suspend fun deleteHistory(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String
    )
}

data class SupabaseRow(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("file_name") val fileName: String,
    @SerializedName("date_enhanced") val dateEnhanced: Long,
    @SerializedName("improvement_score") val improvementScore: Int,
    @SerializedName("original_text") val originalText: String,
    @SerializedName("enhanced_text") val enhancedText: String
)
