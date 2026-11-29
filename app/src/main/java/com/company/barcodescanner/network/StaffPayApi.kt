package com.company.barcodescanner.network

import com.company.barcodescanner.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Query

data class StaffEmployee(val id: String, val employeeCode: String, val name: String)
data class StaffWorkplace(val id: String, val name: String)
data class StaffRate(val id: String, val name: String, val unit: String, val amount: String)
data class StaffWorkItem(val rateId: String, val quantity: String)
data class StaffAttendance(
    val requestId: String, val employeeId: String, val date: String, val status: String,
    val workplaceId: String?, val workItems: List<StaffWorkItem>
)
data class StaffAttendanceReceipt(val id: String)
data class StaffSession(val id: String)
data class StaffIdentity(val user: StaffSession?)

interface StaffPayApi {
    @POST("scan")
    suspend fun scan(@Header("Authorization") token: String, @Body lookup: Map<String, String>): StaffEmployee

    @GET("auth/me")
    suspend fun identity(@Header("Authorization") token: String): StaffIdentity

    @GET("workplaces")
    suspend fun workplaces(@Header("Authorization") token: String): List<StaffWorkplace>

    @GET("rates")
    suspend fun rates(@Header("Authorization") token: String, @Query("date") date: String): List<StaffRate>

    @POST("attendance")
    suspend fun attendance(@Header("Authorization") token: String, @Body attendance: StaffAttendance): StaffAttendanceReceipt
}

object StaffPayClient {
    val configured: Boolean get() = BuildConfig.STAFFPAY_API_URL.startsWith("https://") &&
        BuildConfig.STAFFPAY_API_URL.endsWith("/api/mobile/") && BuildConfig.STAFFPAY_CLIENT_ID.isNotBlank() &&
        BuildConfig.STAFFPAY_TENANT_ID.isNotBlank() && BuildConfig.STAFFPAY_SCOPE.isNotBlank()

    val api: StaffPayApi by lazy {
        check(configured) { "StaffPay connection is not configured." }
        Retrofit.Builder().baseUrl(BuildConfig.STAFFPAY_API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(StaffPayApi::class.java)
    }

    @Volatile var session: Pair<String, String>? = null
}
