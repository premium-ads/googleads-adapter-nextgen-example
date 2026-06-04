package net.premiumads.sample.nextgen

import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.google.android.libraries.ads.mobile.sdk.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.libraries.ads.mobile.sdk.rewardedinterstitial.RewardedInterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import android.widget.ImageView
import android.widget.LinearLayout
import net.premiumads.sdk.adapter.nextgen.PremiumAdsNextGenAdapter
import java.text.SimpleDateFormat
import java.util.*
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var tvLog: TextView
    private lateinit var bannerContainer: FrameLayout
    private lateinit var nativeAdContainer: FrameLayout

    private val appId = "ca-app-pub-2142338037257831~4019498390"
    private val bannerAdUnitId = "ca-app-pub-2142338037257831/3852958639"
    private val interstitialAdUnitId = "ca-app-pub-2142338037257831/1616542060"
    private val rewardedAdUnitId = "ca-app-pub-2142338037257831/6768646189"
    private val nativeAdUnitId = "ca-app-pub-2142338037257831/3433902069"
    private val rewardedInterstitialAdUnitId = "ca-app-pub-2142338037257831/9846792399"
    private val appOpenAdUnitId = "ca-app-pub-2142338037257831/3283026116"

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null
    private var isSdkInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        PremiumAdsNextGenAdapter.setDebug(true)

        tvLog = findViewById(R.id.tvLog)
        bannerContainer = findViewById(R.id.bannerContainer)
        nativeAdContainer = findViewById(R.id.nativeAdContainer)

        val btnBanner = findViewById<Button>(R.id.btnLoadBanner)
        val btnInterstitial = findViewById<Button>(R.id.btnLoadInterstitial)
        val btnRewarded = findViewById<Button>(R.id.btnLoadRewarded)
        val btnNative = findViewById<Button>(R.id.btnLoadNative)
        val btnRewardedInterstitial = findViewById<Button>(R.id.btnLoadRewardedInterstitial)
        val btnAppOpen = findViewById<Button>(R.id.btnLoadAppOpen)

        val allButtons = listOf(btnBanner, btnInterstitial, btnRewarded, btnRewardedInterstitial, btnNative, btnAppOpen)
        allButtons.forEach { it.isEnabled = false }

        log("Initializing Next Gen MobileAds SDK...")

        // Next Gen SDK: initialize must be called on a background thread
        thread {
            MobileAds.initialize(
                this,
                InitializationConfig.Builder(appId).build()
            ) { status ->
                runOnUiThread {
                    log("MobileAds initialized (Next Gen)")
                    isSdkInitialized = true
                    allButtons.forEach { it.isEnabled = true }
                    log("Ready! Tap a button to load ads.")
                }
            }
        }

        btnBanner.setOnClickListener { loadBanner() }
        btnInterstitial.setOnClickListener { loadInterstitial() }
        btnRewarded.setOnClickListener { loadRewarded() }
        btnNative.setOnClickListener { loadNative() }
        btnRewardedInterstitial.setOnClickListener { loadRewardedInterstitial() }
        btnAppOpen.setOnClickListener { loadAppOpen() }
        PremiumAdsNextGenAdapter.setDebug(true)
    }

    private fun loadBanner() {
        log("Loading banner (Next Gen)...")
        val adView = AdView(this)
        bannerContainer.removeAllViews()
        bannerContainer.addView(adView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ))
        val request = BannerAdRequest.Builder(bannerAdUnitId, AdSize.BANNER).build()
        adView.loadAd(request, object : AdLoadCallback<BannerAd> {
            override fun onAdLoaded(ad: BannerAd) {
                log("Banner loaded, adView size: ${adView.width}x${adView.height}")
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                log("Banner failed: ${error.message}")
            }
        })
    }

    private fun loadInterstitial() {
        log("Loading interstitial (Next Gen)...")
        val request = AdRequest.Builder(interstitialAdUnitId).build()
        InterstitialAd.load(request, object : AdLoadCallback<InterstitialAd> {
            override fun onAdLoaded(ad: InterstitialAd) {
                log("Interstitial loaded")
                interstitialAd = ad
                ad.adEventCallback = object : InterstitialAdEventCallback {
                    override fun onAdImpression() { log("Interstitial impression") }
                    override fun onAdClicked() { log("Interstitial clicked") }
                    override fun onAdDismissedFullScreenContent() { log("Interstitial dismissed") }
                    override fun onAdShowedFullScreenContent() { log("Interstitial shown") }
                    override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                        log("Interstitial show failed: ${error.message}")
                    }
                }
                ad.show(this@MainActivity)
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                log("Interstitial failed: ${error.message}")
            }
        })
    }

    private fun loadRewarded() {
        log("Loading rewarded (Next Gen)...")
        val request = AdRequest.Builder(rewardedAdUnitId).build()
        RewardedAd.load(request, object : AdLoadCallback<RewardedAd> {
            override fun onAdLoaded(ad: RewardedAd) {
                log("Rewarded loaded")
                rewardedAd = ad
                ad.adEventCallback = object : RewardedAdEventCallback {
                    override fun onAdImpression() { log("Rewarded impression") }
                    override fun onAdClicked() { log("Rewarded clicked") }
                    override fun onAdDismissedFullScreenContent() { log("Rewarded dismissed") }
                    override fun onAdShowedFullScreenContent() { log("Rewarded shown") }
                    override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                        log("Rewarded show failed: ${error.message}")
                    }
                }
                ad.show(this@MainActivity, OnUserEarnedRewardListener { reward ->
                    log("User earned reward: ${reward.amount} ${reward.type}")
                })
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                log("Rewarded failed: ${error.message}")
            }
        })
    }

    private fun loadRewardedInterstitial() {
        log("Loading rewarded interstitial (Next Gen)...")
        val request = AdRequest.Builder(rewardedInterstitialAdUnitId).build()
        RewardedInterstitialAd.load(request, object : AdLoadCallback<RewardedInterstitialAd> {
            override fun onAdLoaded(ad: RewardedInterstitialAd) {
                log("Rewarded interstitial loaded")
                rewardedInterstitialAd = ad
                ad.adEventCallback = object : RewardedInterstitialAdEventCallback {
                    override fun onAdImpression() { log("Rewarded interstitial impression") }
                    override fun onAdClicked() { log("Rewarded interstitial clicked") }
                    override fun onAdDismissedFullScreenContent() { log("Rewarded interstitial dismissed") }
                    override fun onAdShowedFullScreenContent() { log("Rewarded interstitial shown") }
                    override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                        log("Rewarded interstitial show failed: ${error.message}")
                    }
                }
                ad.show(this@MainActivity, OnUserEarnedRewardListener { reward ->
                    log("Rewarded interstitial reward: ${reward.amount} ${reward.type}")
                })
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                log("Rewarded interstitial failed: ${error.message}")
            }
        })
    }

    private fun loadNative() {
        log("Loading native (Next Gen)...")
        val request = NativeAdRequest.Builder(
            nativeAdUnitId,
            listOf(NativeAd.NativeAdType.NATIVE)
        ).build()

        NativeAdLoader.load(request, object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                log("Native loaded: headline='${nativeAd.headline}'")
                runOnUiThread { displayNativeAd(nativeAd) }
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                log("Native failed: ${error.message}")
            }
        })
    }

    private fun loadAppOpen() {
        log("Loading app open (Next Gen)...")
        val request = AdRequest.Builder(appOpenAdUnitId).build()
        AppOpenAd.load(request, object : AdLoadCallback<AppOpenAd> {
            override fun onAdLoaded(ad: AppOpenAd) {
                log("App open loaded")
                appOpenAd = ad
                ad.show(this@MainActivity)
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                log("App open failed: ${error.message}")
            }
        })
    }

    private fun displayNativeAd(nativeAd: NativeAd) {
        // Inflate XML layout with NativeAdView as root
        val adView = layoutInflater.inflate(R.layout.native_ad_layout, null) as NativeAdView

        // Assign asset views to NativeAdView properties
        adView.headlineView = adView.findViewById<TextView>(R.id.ad_headline).apply {
            text = nativeAd.headline ?: ""
        }
        adView.bodyView = adView.findViewById<TextView>(R.id.ad_body).apply {
            text = nativeAd.body ?: ""
            visibility = if (nativeAd.body != null) android.view.View.VISIBLE else android.view.View.GONE
        }
        adView.callToActionView = adView.findViewById<Button>(R.id.ad_call_to_action).apply {
            text = nativeAd.callToAction ?: ""
            visibility = if (nativeAd.callToAction != null) android.view.View.VISIBLE else android.view.View.GONE
        }
        adView.iconView = adView.findViewById<ImageView>(R.id.ad_app_icon).apply {
            nativeAd.icon?.let { setImageDrawable(it.drawable) }
            visibility = if (nativeAd.icon != null) android.view.View.VISIBLE else android.view.View.GONE
        }
        adView.advertiserView = adView.findViewById<TextView>(R.id.ad_advertiser).apply {
            text = nativeAd.advertiser ?: ""
            visibility = if (nativeAd.advertiser != null) android.view.View.VISIBLE else android.view.View.GONE
        }

        val mediaView = adView.findViewById<MediaView>(R.id.ad_media)
        val fallbackImage = adView.findViewById<ImageView>(R.id.ad_image_fallback)
        val mediaContent = nativeAd.mediaContent
        if (mediaContent != null) {
            mediaView.mediaContent = mediaContent
            mediaView.visibility = android.view.View.VISIBLE
            fallbackImage.visibility = android.view.View.GONE
        } else {
            // Image-only ads bridged through mediation don't populate MediaContent.
            // Fall back to rendering nativeAd.image in a plain ImageView.
            mediaView.visibility = android.view.View.GONE
            val drawable = nativeAd.image?.drawable
            if (drawable != null) {
                fallbackImage.setImageDrawable(drawable)
                fallbackImage.visibility = android.view.View.VISIBLE
            } else {
                fallbackImage.visibility = android.view.View.GONE
            }
        }

        // Set event callback BEFORE registering
        nativeAd.adEventCallback = object : com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdEventCallback {
            override fun onAdImpression() { log("Native impression") }
            override fun onAdClicked() { log("Native clicked") }
        }

        // Register native ad — SDK handles all click tracking on registered asset views
        adView.registerNativeAd(nativeAd, mediaView)

        nativeAdContainer.removeAllViews()
        nativeAdContainer.addView(adView)
        log("Native ad displayed")
    }

    private fun log(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        runOnUiThread {
            tvLog.append("\n[$timestamp] $message")
        }
    }
}
