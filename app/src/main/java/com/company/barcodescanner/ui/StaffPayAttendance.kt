package com.company.barcodescanner.ui

import android.content.Intent
import android.net.Uri
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.company.barcodescanner.BuildConfig
import com.company.barcodescanner.network.StaffAttendance
import com.company.barcodescanner.network.StaffEmployee
import com.company.barcodescanner.network.StaffPayClient
import com.company.barcodescanner.network.StaffWorkItem
import com.company.barcodescanner.offline.AppDatabase
import com.company.barcodescanner.offline.QueuedAttendance
import com.company.barcodescanner.util.StaffPaySyncWorker
import com.google.gson.Gson
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import retrofit2.HttpException

class StaffPayAttendance(private val activity: MainActivity, private val status: TextView) {
    private val authorization = AuthorizationService(activity)

    fun signInIntent(): Intent {
        val authority = "https://login.microsoftonline.com/" + BuildConfig.STAFFPAY_TENANT_ID + "/oauth2/v2.0"
        val configuration = AuthorizationServiceConfiguration(Uri.parse("$authority/authorize"), Uri.parse("$authority/token"))
        val request = AuthorizationRequest.Builder(
            configuration, BuildConfig.STAFFPAY_CLIENT_ID, ResponseTypeValues.CODE,
            Uri.parse("com.company.barcodescanner:/oauth2redirect")
        ).setScope(BuildConfig.STAFFPAY_SCOPE).setPrompt("select_account").build()
        return authorization.getAuthorizationRequestIntent(request)
    }

    fun completeSignIn(intent: Intent?) {
        val response = intent?.let { AuthorizationResponse.fromIntent(it) }
        if (response == null) {
            status.text = "Sign-in did not complete."
            return
        }
        authorization.performTokenRequest(response.createTokenExchangeRequest()) { result, _ ->
            val token = result?.accessToken?.let { "Bearer $it" }
            if (token == null) {
                status.text = "Could not sign in. Try again."
                return@performTokenRequest
            }
            activity.lifecycleScope.launch {
                try {
                    val user = StaffPayClient.api.identity(token).user ?: error("StaffPay access required.")
                    StaffPayClient.session = user.id to token
                    updateQueueStatus()
                    scheduleSync()
                } catch (failure: CancellationException) {
                    throw failure
                } catch (_: Exception) {
                    status.text = "StaffPay could not verify your access."
                }
            }
        }
    }

    fun open(barcode: String, complete: () -> Unit) {
        val session = StaffPayClient.session
        if (session == null) {
            status.text = "Sign in before scanning."
            complete()
            return
        }
        activity.lifecycleScope.launch {
            try {
                val employee = StaffPayClient.api.scan(session.second, mapOf("barcode" to barcode))
                selectDate(employee, barcode, session, complete)
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                showError(failure)
                complete()
            }
        }
    }

    private fun selectDate(employee: StaffEmployee, barcode: String, session: Pair<String, String>, complete: () -> Unit) {
        val dateInput = EditText(activity).apply {
            hint = "YYYY-MM-DD"
            setText(LocalDate.now().toString())
        }
        val dialog = AlertDialog.Builder(activity).setTitle(employee.name + " · " + employee.employeeCode)
            .setView(dateInput).setNegativeButton("Cancel") { _, _ -> complete() }
            .setPositiveButton("Continue", null).setOnCancelListener { complete() }.create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val date = runCatching { LocalDate.parse(dateInput.text.toString()).toString() }.getOrNull()
                if (date == null) {
                    dateInput.error = "Enter a valid date."
                    return@setOnClickListener
                }
                dialog.dismiss()
                activity.lifecycleScope.launch {
                    try {
                        openForm(employee, barcode, session, date, complete)
                    } catch (failure: CancellationException) {
                        throw failure
                    } catch (failure: Exception) {
                        showError(failure)
                        complete()
                    }
                }
            }
        }
        dialog.show()
    }

    private suspend fun openForm(employee: StaffEmployee, barcode: String, session: Pair<String, String>, date: String, complete: () -> Unit) {
        val workplaces = StaffPayClient.api.workplaces(session.second)
        val rates = StaffPayClient.api.rates(session.second, date)
        val statuses = listOf("Present", "Half day", "Absent", "Paid leave", "Unpaid leave")
        val form = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 16, 32, 16)
        }
        fun addSpinner(label: String, choices: List<String>): Spinner {
            form.addView(TextView(activity).apply { text = label })
            return Spinner(activity).apply {
                adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_dropdown_item, choices)
                contentDescription = label
                form.addView(this)
            }
        }
        val attendanceStatus = addSpinner("Attendance status", statuses)
        val workplace = addSpinner("Workplace", listOf("Choose a workplace") + workplaces.map { it.name })
        val quantities = rates.map { rate ->
            form.addView(TextView(activity).apply { text = "${rate.name} · ${rate.amount} / ${rate.unit}" })
            EditText(activity).apply {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                hint = "Quantity for ${rate.name}"
                form.addView(this)
            }
        }
        val error = TextView(activity).apply { form.addView(this) }
        val dialog = AlertDialog.Builder(activity).setTitle("${employee.name} · $date")
            .setView(ScrollView(activity).apply { addView(form) })
            .setNegativeButton("Cancel") { _, _ -> complete() }.setOnCancelListener { complete() }
            .setPositiveButton("Review", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val selected = attendanceStatus.selectedItem as String
                val worked = selected == "Present" || selected == "Half day"
                val unpaid = selected == "Absent" || selected == "Unpaid leave"
                val location = if (worked) workplaces.getOrNull(workplace.selectedItemPosition - 1) else null
                val items = mutableListOf<StaffWorkItem>()
                var estimate = BigDecimal.ZERO
                if (!unpaid) {
                    for ((index, field) in quantities.withIndex()) {
                        val value = field.text.toString()
                        if (value.isBlank()) continue
                        val quantity = value.toBigDecimalOrNull()
                        if (quantity == null || quantity.signum() <= 0 || quantity.scale() > 4 || quantity > BigDecimal("10000")) {
                            field.error = "Enter a positive quantity with up to four decimal places."
                            return@setOnClickListener
                        }
                        val rate = rates[index]
                        items.add(StaffWorkItem(rate.id, quantity.toPlainString()))
                        val line = BigDecimal(rate.amount).multiply(quantity).setScale(2, RoundingMode.HALF_UP)
                        estimate += if (selected == "Half day" && rate.unit in listOf("shift", "day")) line.divide(BigDecimal("2")) else line
                    }
                }
                if ((worked && location == null) || (!unpaid && items.isEmpty())) {
                    error.text = "Select a workplace for worked attendance and enter quantities for paid attendance."
                    return@setOnClickListener
                }
                val attendance = StaffAttendance(UUID.randomUUID().toString(), employee.id, date, selected, location?.id, items)
                AlertDialog.Builder(activity).setTitle("Confirm attendance")
                    .setMessage("Estimated pay ₹" + estimate.setScale(2, RoundingMode.HALF_UP).toPlainString())
                    .setNegativeButton("Back", null).setPositiveButton("Confirm") { _, _ ->
                        dialog.dismiss()
                        activity.lifecycleScope.launch {
                            try {
                                if (StaffPayClient.session?.first != session.first) error("Session changed.")
                                val queue = AppDatabase.get(activity).attendanceQueue()
                                queue.enqueue(QueuedAttendance(attendance.requestId, session.first, barcode,
                                    System.currentTimeMillis(), Gson().toJson(attendance)))
                                updateQueueStatus()
                                scheduleSync()
                            } catch (failure: CancellationException) {
                                throw failure
                            } catch (failure: Exception) {
                                showError(failure)
                            } finally {
                                complete()
                            }
                        }
                    }.show()
            }
        }
        dialog.show()
    }

    suspend fun updateQueueStatus() {
        val actorId = StaffPayClient.session?.first ?: return
        val queue = AppDatabase.get(activity).attendanceQueue()
        status.text = "Pending: ${queue.pending(actorId).size} · Conflicts: ${queue.conflicts(actorId)}"
    }

    private fun scheduleSync() {
        val work = OneTimeWorkRequestBuilder<StaffPaySyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build()
        WorkManager.getInstance(activity).enqueueUniqueWork("staffpay-attendance", ExistingWorkPolicy.APPEND_OR_REPLACE, work)
    }

    private fun showError(failure: Exception) {
        status.text = when ((failure as? HttpException)?.code()) {
            401 -> { StaffPayClient.session = null; "Session expired. Sign in again." }
            403 -> "Your StaffPay role cannot record attendance."
            404 -> "Barcode was not found."
            409 -> "Employee or workplace is inactive."
            else -> "StaffPay could not load or save attendance."
        }
    }

    fun dispose() = authorization.dispose()
}
