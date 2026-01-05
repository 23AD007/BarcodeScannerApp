package com.company.barcodescanner.util

import android.content.Context
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.company.barcodescanner.network.ApiClient
import com.company.barcodescanner.network.ScanRequest
import com.company.barcodescanner.offline.AppDatabase

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val db = AppDatabase.get(applicationContext)
        val dao = db.offlineScanDao()
        val offlineScans = dao.getAll()

        if (offlineScans.isEmpty()) {
            return Result.success()
        }

        for (scan in offlineScans) {
            try {
                val request = ScanRequest(
                    barcode = scan.barcode,
                    deviceId = Build.MODEL
                )
                val response = ApiClient.api.scanBarcode(request)

                if (response["success"] == true) {
                    // Sent successfully → delete
                    dao.deleteById(scan.id)
                } else {
                    // A server error occurred or success was false, retry later
                    return Result.retry()
                }
            } catch (e: Exception) {
                // A network failure occurred (e.g., no internet), retry later
                return Result.retry()
            }
        }

        return Result.success()
    }
}
