package com.detectiveme

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import com.detectiveme.halper.LocaleHelper
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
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

    fun showInterstitial(activity: Activity, progressBar: View, loadingBackground: View) {
        fun hideLoading() {
            progressBar.clearAnimation()
            progressBar.visibility = GONE
            loadingBackground.visibility = GONE
        }

        val pulse: Animation = AnimationUtils.loadAnimation(activity, R.anim.pulse)
        progressBar.startAnimation(pulse)
        progressBar.visibility = VISIBLE
        loadingBackground.visibility = VISIBLE

        InterstitialAd.load(
            activity,
            activity.getString(R.string.key_full),
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    if (activity.isFinishing || activity.isDestroyed || !progressBar.isAttachedToWindow) {
                        hideLoading()
                        return
                    }

                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() = hideLoading()

                        override fun onAdFailedToShowFullScreenContent(error: AdError) = hideLoading()
                    }
                    ad.show(activity)
                }

                override fun onAdFailedToLoad(error: LoadAdError) = hideLoading()
            }
        )
    }
}
