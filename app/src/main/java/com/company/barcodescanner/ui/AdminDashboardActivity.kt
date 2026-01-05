package com.company.barcodescanner.ui

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.company.barcodescanner.R
import com.company.barcodescanner.network.ApiClient
import kotlinx.coroutines.launch

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var txtSummary: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        txtSummary = findViewById(R.id.txtSummary)
        loadSummary()
    }

    private fun loadSummary() {
        lifecycleScope.launch {
            try {
                val s = ApiClient.api.adminSummary()
                txtSummary.text = """
                    Total scans: ${s.totalScans}
                    Today: ${s.todayScans}
                    This month: ${s.monthScans}
                    Total people: ${s.totalPeople}
                """.trimIndent()
                Log.d("API_SUCCESS", "Admin Summary: $s")
            } catch (e: Exception) {
                txtSummary.text = "Failed to load admin data"
                Log.e("API_ERROR", "Admin Summary Error: ${e.message}", e)
            }
        }
    }
}
