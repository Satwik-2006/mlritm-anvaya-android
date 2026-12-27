package com.mlritm.anvaya

import android.app.Application
import android.webkit.CookieManager

class AnvayaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CookieManager.getInstance().setAcceptCookie(true)
    }
}
