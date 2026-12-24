package com.bimbochain.wallet

import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.startapp.sdk.adsbase.Ad
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.StartAppSDK
import com.startapp.sdk.adsbase.adlisteners.AdDisplayListener
import com.startapp.sdk.adsbase.adlisteners.AdEventListener

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var startMiningAd: StartAppAd
    private lateinit var boostAd: StartAppAd

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        StartAppSDK.init(this, "211555506", false)
        StartAppAd.disableSplash()

        startMiningAd = StartAppAd(this)
        boostAd = StartAppAd(this)
        preloadAds()

        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(WebAppInterface(), "AndroidApp")
        webView.loadUrl("https://bimbochain.com")
        setContentView(webView)
    }

    private fun preloadAds() {
        startMiningAd.loadAd(StartAppAd.AdMode.REWARDED_VIDEO, object : AdEventListener {
            override fun onReceiveAd(ad: Ad) {}
            override fun onFailedToReceiveAd(ad: Ad?) {}
        })
        boostAd.loadAd(StartAppAd.AdMode.VIDEO, object : AdEventListener {
            override fun onReceiveAd(ad: Ad) {}
            override fun onFailedToReceiveAd(ad: Ad?) {}
        })
    }

    inner class WebAppInterface {
        @JavascriptInterface
        fun showAd(actionType: String) {
            runOnUiThread {
                val isBonus = (actionType == "bonus")
                val targetAd = if (isBonus) boostAd else startMiningAd

                if (targetAd.isReady) {
                    if (!isBonus) {
                        targetAd.setVideoListener {
                            webView.evaluateJavascript("confirmaReclamaAdMobVizionata('$actionType');", null)
                            preloadAds()
                        }
                        targetAd.showAd()
                    } else {
                        targetAd.showAd(object : AdDisplayListener {
                            override fun adHidden(ad: Ad) {
                                webView.evaluateJavascript("confirmaReclamaAdMobVizionata('$actionType');", null)
                                preloadAds()
                            }
                            override fun adDisplayed(ad: Ad) {}
                            override fun adClicked(ad: Ad) {}
                            override fun adNotDisplayed(ad: Ad) {
                                webView.evaluateJavascript("if(window.fallbackWebAd) fallbackWebAd('$actionType');", null)
                            }
                        })
                    }
                } else {
                    webView.evaluateJavascript("if(window.fallbackWebAd) fallbackWebAd('$actionType');", null)
                    preloadAds()
                }
            }
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
