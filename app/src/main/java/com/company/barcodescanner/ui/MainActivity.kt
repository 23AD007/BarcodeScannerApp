package com.company.barcodescanner.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.company.barcodescanner.BuildConfig
import com.company.barcodescanner.R
import com.company.barcodescanner.camera.BarcodeAnalyzer
import com.company.barcodescanner.network.ApiClient
import com.company.barcodescanner.network.PersonDetailsResponse
import com.company.barcodescanner.network.ScanRequest
import com.company.barcodescanner.network.StaffPayClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var txtStatus: TextView
    private lateinit var txtDetails: TextView

    private var staffPay: StaffPayAttendance? = null
    private val signIn = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { staffPay?.completeSignIn(it.data) }

    private var lastBarcode: String? = null
    private var scanningEnabled = true

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startCamera()
        } else {
            txtStatus.text = "Camera permission is required to use the scanner."
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewView = findViewById(R.id.previewView)
        txtStatus = findViewById(R.id.txtStatus)
        txtDetails = findViewById(R.id.txtDetails)

        findViewById<Button>(R.id.btnDetails).setOnClickListener {
            lastBarcode?.let { fetchDetails(it) }
        }

        findViewById<Button>(R.id.btnAdmin).setOnClickListener {
            startActivity(Intent(this, AdminDashboardActivity::class.java))
        }

        if (StaffPayClient.configured) {
            val integration = StaffPayAttendance(this, txtStatus)
            staffPay = integration
            findViewById<Button>(R.id.btnAdmin).apply {
                text = "StaffPay sign-in"
                setOnClickListener { signIn.launch(integration.signInIntent()) }
            }
            findViewById<Button>(R.id.btnDetails).apply {
                text = "Sync status"
                setOnClickListener { lifecycleScope.launch { integration.updateQueueStatus() } }
            }
        } else if (!BuildConfig.ENABLE_LEGACY_SCANNER) {
            txtStatus.text = "StaffPay connection is not configured."
            findViewById<Button>(R.id.btnAdmin).isEnabled = false
            findViewById<Button>(R.id.btnDetails).isEnabled = false
            return
        }
        checkCameraPermission()
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                startCamera()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val analyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analyzer.setAnalyzer(
                ContextCompat.getMainExecutor(this),
                BarcodeAnalyzer { barcode ->
                    if (scanningEnabled) {
                        scanningEnabled = false
                        runOnUiThread {
                            txtStatus.text = "Barcode scanned"
                        }
                        sendScan(barcode)
                    }
                }
            )

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analyzer
            )
        }, ContextCompat.getMainExecutor(this))
    }

    private fun sendScan(barcode: String) {
        staffPay?.let { integration -> integration.open(barcode, ::resetScanner); return }
        lastBarcode = barcode

        lifecycleScope.launch {
            try {
                val request = ScanRequest(
                    barcode = barcode,
                    deviceId = Build.MODEL
                )
                val response = ApiClient.api.scanBarcode(request)
                val message = response["message"] as? String ?: "No message"
                txtStatus.text = "Server Response: $message"
                Log.d("API_SUCCESS", "Response: $response")
            } catch (e: Exception) {
                txtStatus.text = "API Error"
                Log.e("API_ERROR", "Error: ${e.message}", e)
            } finally {
                resetScanner()
            }
        }
    }

    private fun fetchDetails(barcode: String) {
        lifecycleScope.launch {
            try {
                val d = ApiClient.api.getDetails(barcode)
                txtDetails.text = """
                    Name: ${d.name}
                    Barcode: ${d.barcode}
                    Total scans: ${d.totalScans}
                    Today: ${d.todayScans}
                    This month: ${d.monthScans}
                    Last scan: ${d.lastScannedAt}
                """.trimIndent()
                Log.d("API_SUCCESS", "Details: $d")
            } catch (e: Exception) {
                txtDetails.text = "Failed to fetch details"
                Log.e("API_ERROR", "Details Error: ${e.message}", e)
            }
        }
    }

    override fun onDestroy() {
        staffPay?.dispose()
        super.onDestroy()
    }

    private fun resetScanner() {
        previewView.postDelayed({ scanningEnabled = true }, 3000)
    }
}
