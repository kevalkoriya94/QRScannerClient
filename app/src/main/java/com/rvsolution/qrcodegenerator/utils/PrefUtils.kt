package com.rvsolution.qrcodegenerator.utils

import android.content.Context
import android.content.SharedPreferences
import com.rvsolution.qrcodegenerator.R

object PrefUtils {

    private fun getSharePreference(context: Context): SharedPreferences {
        return context.getSharedPreferences("MyPreferences", Context.MODE_PRIVATE)
    }

    fun storeString(context: Context, key: String, themeValue: String) {
        getSharePreference(context).edit().putString(key, themeValue).apply()
    }

    fun getString(context: Context, key: String): String {
        return getSharePreference(context).getString(key, context.getString(R.string.system_default)).toString()
    }
}