package com.example.myapplication

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

// ---------------- Data Classes ----------------
data class CallFeatures(
    val calls_last_24h: Int,
    val calls_last_7d: Int,
    val avg_duration_seconds: Float,
    val ratio_missed_calls: Float,
    val is_in_contacts: Int
)

data class CallResponse(
    val prediction: String,
    val probability: Map<String, Float>
)

data class SMSFeatures(val text: String)

data class SMSResponse(
    val spam_prob: Float,
    val label: String
)

// ---------------- Retrofit API ----------------
interface ApiService {
    @POST("/predict_call")
    fun predictCall(@Body features: CallFeatures): Call<CallResponse>

    @POST("/predict_sms")
    fun predictSms(@Body features: SMSFeatures): Call<SMSResponse>
}
