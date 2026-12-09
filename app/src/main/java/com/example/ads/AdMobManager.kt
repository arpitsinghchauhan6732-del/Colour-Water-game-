package com.example.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AdLoadState {
    IDLE,
    LOADING,
    READY,
    UNAVAILABLE
}

class AdMobManager(private val context: Context) {

    private var rewardedAd: RewardedAd? = null
    private var initialized = false

    private val _adState = MutableStateFlow(AdLoadState.IDLE)
    val adState: StateFlow<AdLoadState> = _adState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun initialize() {
        if (initialized) return
        initialized = true
        try {
            MobileAds.initialize(context) {
                loadRewardedAd()
            }
        } catch (_: Throwable) {
            _adState.value = AdLoadState.UNAVAILABLE
            _statusMessage.value = "AdMob test SDK waiting for Play Services."
        }
    }

    fun loadRewardedAd() {
        if (_adState.value == AdLoadState.LOADING || rewardedAd != null) return
        _adState.value = AdLoadState.LOADING
        _statusMessage.value = null
        try {
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                context,
                TEST_REWARDED_AD_UNIT_ID,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _adState.value = AdLoadState.READY
                        _statusMessage.value = null
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        _adState.value = AdLoadState.UNAVAILABLE
                        _statusMessage.value = "Test ad unavailable (${error.message}). Check network and retry."
                    }
                }
            )
        } catch (t: Throwable) {
            rewardedAd = null
            _adState.value = AdLoadState.UNAVAILABLE
            _statusMessage.value = "Ad load failed: ${t.localizedMessage ?: "Offline"}"
        }
    }

    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onError: (String) -> Unit
    ) {
        val currentAd = rewardedAd
        if (activity == null) {
            onError("No active window to display test ad.")
            return
        }
        if (currentAd == null) {
            loadRewardedAd()
            onError("Loading Google AdMob test rewarded ad... Tap again in a moment.")
            return
        }

        currentAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _adState.value = AdLoadState.IDLE
                loadRewardedAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _adState.value = AdLoadState.UNAVAILABLE
                onError("Could not show test ad: ${error.message}")
                loadRewardedAd()
            }
        }

        currentAd.show(activity) {
            onRewardEarned()
        }
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    companion object {
        // Official Google AdMob Android Test Rewarded Ad Unit ID
        const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }
}
