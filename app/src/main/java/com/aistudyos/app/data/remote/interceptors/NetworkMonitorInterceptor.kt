package com.aistudyos.app.data.remote.interceptors

import android.content.Context
import com.aistudyos.app.core.common.models.AppException
import com.aistudyos.app.core.common.utils.NetworkUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * Throws [AppException.NetworkException] before network call when offline.
 */
class NetworkMonitorInterceptor @Inject constructor(
    @ApplicationContext private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!NetworkUtils.isConnected(context)) {
            throw AppException.NetworkException()
        }
        return chain.proceed(chain.request())
    }
}
