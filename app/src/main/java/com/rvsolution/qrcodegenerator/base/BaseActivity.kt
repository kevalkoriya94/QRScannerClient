package com.rvsolution.qrcodegenerator.base

import android.content.res.Configuration
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.rvsolution.qrcodegenerator.R
import com.rvsolution.qrcodegenerator.utils.Const
import com.rvsolution.qrcodegenerator.utils.PrefUtils


open class BaseActivity : AppCompatActivity() {

    fun setCustomTheme(main: String) {
        val themeValue = PrefUtils.getString(this, Const.THEME_VALUE)
        Log.e("TAG", "onResume: "+themeValue)
        val nightModeFlags: Int =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        Log.e("TAG", "onResume: setCustomTheme "+main)
        when (themeValue) {
            getString(R.string.light) -> {
                setTheme(R.style.LightTheme)
            }
            getString(R.string.dark) -> {
                setTheme(R.style.DarkTheme)
            }
            getString(R.string.system_default) -> {
                when (nightModeFlags) {
                    Configuration.UI_MODE_NIGHT_YES -> {
                        setTheme(R.style.DarkTheme)
                    }
                    Configuration.UI_MODE_NIGHT_NO -> {
                        setTheme(R.style.LightTheme)
                    }
                    Configuration.UI_MODE_NIGHT_UNDEFINED -> {}
                }
            }
        }
    }
}