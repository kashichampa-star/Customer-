package com.example.data

import android.content.Context
import android.content.SharedPreferences

class BusinessPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("kashidas_prefs", Context.MODE_PRIVATE)

    var businessName: String
        get() = prefs.getString("business_name", "Kashi Das") ?: "Kashi Das"
        set(value) = prefs.edit().putString("business_name", value).apply()

    var businessSubtitle: String
        get() = prefs.getString("business_subtitle", "My Business") ?: "My Business"
        set(value) = prefs.edit().putString("business_subtitle", value).apply()

    var phoneNumber: String
        get() = prefs.getString("phone_number", "+91 8822340363") ?: "+91 8822340363"
        set(value) = prefs.edit().putString("phone_number", value).apply()

    var upiId: String
        get() = prefs.getString("upi_id", "8822340363@paytm") ?: "8822340363@paytm"
        set(value) = prefs.edit().putString("upi_id", value).apply()
}
