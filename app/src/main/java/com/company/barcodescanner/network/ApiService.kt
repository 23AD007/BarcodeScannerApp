package com.company.barcodescanner.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("scan")
    suspend fun scanBarcode(
        @Body request: ScanRequest
    ): Map<String, Any>

    @GET("details/{barcode}")
    suspend fun getDetails(
        @Path("barcode") barcode: String
    ): PersonDetailsResponse

    @GET("admin/summary")
    suspend fun adminSummary(): AdminSummaryResponse
}
