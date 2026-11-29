package com.company.barcodescanner.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.company.barcodescanner.network.StaffAttendance
import com.company.barcodescanner.network.StaffPayClient
import com.company.barcodescanner.offline.AppDatabase
import com.google.gson.Gson
import java.io.IOException
import retrofit2.HttpException

class StaffPaySyncWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val (actorId, token) = StaffPayClient.session ?: return Result.success()
        val queue = AppDatabase.get(applicationContext).attendanceQueue()
        for (record in queue.pending(actorId)) {
            if (StaffPayClient.session?.first != actorId) return Result.success()
            try {
                val attendance = Gson().fromJson(record.payload, StaffAttendance::class.java)
                StaffPayClient.api.attendance(token, attendance)
                queue.complete(record.requestId)
            } catch (_: IOException) {
                return Result.retry()
            } catch (failure: HttpException) {
                when (failure.code()) {
                    401 -> {
                        if (StaffPayClient.session?.second == token) StaffPayClient.session = null
                        return Result.success()
                    }
                    403 -> return Result.success()
                    400, 404, 409, 422 -> queue.setStatus(record.requestId, "conflict")
                    else -> return Result.retry()
                }
            }
        }
        return Result.success()
    }
}
