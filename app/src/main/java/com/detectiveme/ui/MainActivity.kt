package com.detectiveme.ui

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.detectiveme.R
import com.detectiveme.halper.LocaleHelper


class MainActivity : AppCompatActivity() {
    private val sharedPrefFile = "kotlinsharedpreference"
    private val LANG_KEY = "lang"
    private lateinit var sharedPreferences: SharedPreferences
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 35) {
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.cl_main)) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom)
            insets
        }
        sharedPreferences = this.getSharedPreferences(
            sharedPrefFile,
            Context.MODE_PRIVATE
        )
        if (sharedPreferences.getString(LANG_KEY, "en") != null) {
            LocaleHelper().setLocale(
                this,
                sharedPreferences.getString(LANG_KEY, "en")!!
            )
        } else{
            LocaleHelper().setLocale(
                this,
                "en"
            )
        }
    }

    override fun onRestart() {
        LocaleHelper().setLocale(this, sharedPreferences.getString(LANG_KEY, "en")!!)
        super.onRestart()
    }
    override fun onResume() {
        LocaleHelper().setLocale(this, sharedPreferences.getString(LANG_KEY, "en")!!)
        super.onResume()
    }

}