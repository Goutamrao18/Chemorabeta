package com.example.util

import android.content.Context
import android.content.Intent
import androidx.annotation.ColorInt
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri

object ChemoraWebLinks {
    const val BASE_URL = "https://chemora.runs-on.dev/"
    const val EXPERIMENTS_URL = "https://chemora.runs-on.dev/experiments"
    const val LEARN_URL = "https://chemora.runs-on.dev/learn"
    const val PRIVACY_URL = "https://chemora.runs-on.dev/privacy"
    const val TERMS_URL = "https://chemora.runs-on.dev/terms"
    const val COOKIE_POLICY_URL = "https://chemora.runs-on.dev/cookie-policy"

    val allUrls: List<String> = listOf(
        BASE_URL,
        EXPERIMENTS_URL,
        LEARN_URL,
        PRIVACY_URL,
        TERMS_URL,
        COOKIE_POLICY_URL
    )

    fun openInCustomTab(
        context: Context,
        url: String,
        @ColorInt toolbarColor: Int? = null
    ) {
        val uri = url.toUri()
        val launchedCustomTab = runCatching {
            val builder = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                .setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)

            if (toolbarColor != null) {
                val colorParams = CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(toolbarColor)
                    .setNavigationBarColor(toolbarColor)
                    .build()
                builder.setDefaultColorSchemeParams(colorParams)
            }

            val customTabsIntent = builder.build()
            customTabsIntent.launchUrl(context, uri)
        }.isSuccess

        if (!launchedCustomTab) {
            runCatching {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
            }
        }
    }
}
