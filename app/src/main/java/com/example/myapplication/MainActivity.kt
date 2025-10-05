package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private val PERMISSION_REQUEST_CODE = 100

    private lateinit var callStatus: TextView
    private lateinit var smsStatus: TextView
    private lateinit var btnCheckCall: Button
    private lateinit var btnCheckSms: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Edge-to-edge insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Views
        callStatus = findViewById(R.id.callStatus)
        smsStatus = findViewById(R.id.smsStatus)
        btnCheckCall = findViewById(R.id.btnCheckCall)
        btnCheckSms = findViewById(R.id.btnCheckSms)

        // Request permissions at startup
        checkAndRequestPermissions()

        // Button click listeners
        btnCheckCall.setOnClickListener { checkCallSpam() }
        btnCheckSms.setOnClickListener { checkSmsSpam() }
    }

    // 🔹 Permission Handling
    private fun checkAndRequestPermissions() {
        val permissions = arrayOf(
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS
        )

        val neededPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (neededPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                neededPermissions.toTypedArray(),
                PERMISSION_REQUEST_CODE
            )
        } else {
            Toast.makeText(this, "All permissions already granted", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "Permissions granted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Some permissions were denied.", Toast.LENGTH_LONG).show()
            }
        }
    }

    // 🔹 Call Spam API
    private fun checkCallSpam() {
        val features = CallFeatures(
            calls_last_24h = 5,
            calls_last_7d = 15,
            avg_duration_seconds = 45.0f,
            ratio_missed_calls = 0.4f,
            is_in_contacts = 0
        )

        RetrofitClient.instance.predictCall(features)
            .enqueue(object : Callback<CallResponse> {
                override fun onResponse(call: Call<CallResponse>, response: Response<CallResponse>) {
                    if (response.isSuccessful) {
                        val res = response.body()
                        callStatus.text =
                            "Prediction: ${res?.prediction}\nProb: ${res?.probability}"
                    } else {
                        callStatus.text = "Error: ${response.code()}"
                    }
                }

                override fun onFailure(call: Call<CallResponse>, t: Throwable) {
                    callStatus.text = "Failed: ${t.message}"
                }
            })
    }

    // 🔹 SMS Spam API
    private fun checkSmsSpam() {
        val features = SMSFeatures(text = "Congratulations! You won a free prize!")

        RetrofitClient.instance.predictSms(features)
            .enqueue(object : Callback<SMSResponse> {
                override fun onResponse(call: Call<SMSResponse>, response: Response<SMSResponse>) {
                    if (response.isSuccessful) {
                        val res = response.body()
                        smsStatus.text =
                            "Prediction: ${res?.label}\nProb: ${res?.spam_prob}"
                    } else {
                        smsStatus.text = "Error: ${response.code()}"
                    }
                }

                override fun onFailure(call: Call<SMSResponse>, t: Throwable) {
                    smsStatus.text = "Failed: ${t.message}"
                }
            })
    }
}
