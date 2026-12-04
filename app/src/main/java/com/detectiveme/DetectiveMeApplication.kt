package com.detectiveme

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.detectiveme.halper.LocaleHelper
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.LoadAdError

class DetectiveMeApplication : Application() {

    private val sharedPrefFile = "kotlinsharedpreference"
    private val LANG_KEY = "lang"

    override fun onCreate() {
        super.onCreate()
        val sharedPreferences: SharedPreferences = this.getSharedPreferences(
            sharedPrefFile,
            Context.MODE_PRIVATE
        )
        if (sharedPreferences.getString(LANG_KEY, "en") != null) {
            LocaleHelper().setLocale(
                applicationContext,
                sharedPreferences.getString(LANG_KEY, "en")!!
            )
        } else {
            LocaleHelper().setLocale(
                applicationContext,
                "en"
            )
        }
    }

    private var interstitial: InterstitialAd? = null
    private var loadedAt = 0L
    private var loading = false

    fun preloadInterstitial() {
        if (loading) return
        loading = true
        InterstitialAd.load(this, getString(R.string.key_full), AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loading = false
                    loadedAt = android.os.SystemClock.elapsedRealtime()
                    interstitial = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading = false
                    interstitial = null
                }
            })
    }

    fun showReadyInterstitial(activity: Activity) {
        val ad = interstitial ?: return
        interstitial = null
        if (android.os.SystemClock.elapsedRealtime() - loadedAt < 3_600_000 &&
            !activity.isFinishing && !activity.isDestroyed) {
            ad.show(activity)
        }
    }
}
