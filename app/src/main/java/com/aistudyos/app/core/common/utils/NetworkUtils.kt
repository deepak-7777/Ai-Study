package com.aistudyos.app.core.common.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.aistudyos.app.core.common.models.AppException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object NetworkUtils {
    fun isConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

/**
 * Maps raw exceptions to typed [AppException].
 */
fun Throwable.toAppException(): AppException = when (this) {
    is AppException         -> this
    is SocketTimeoutException,
    is UnknownHostException -> AppException.NetworkException()
    is IOException          -> AppException.NetworkException(message ?: "IO Error")
    is HttpException        -> when (code()) {
        401  -> AppException.UnauthorizedException()
        404  -> AppException.NotFoundException()
        in 500..599 -> AppException.ServerException()
        else -> AppException.HttpException(code(), message())
    }
    else -> AppException.UnknownException(message ?: "Unknown error")
}
