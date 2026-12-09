package com.nuvio.tv.core.diagnostics

import okhttp3.Interceptor
import okhttp3.Response

/** ron1n-tv: passa oltre senza registrare nulla (prima lasciava tracce per Sentry). */
class SentryNetworkBreadcrumbInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(chain.request())
}
