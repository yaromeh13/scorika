package ir.scorika.core.network

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException

class NetworkInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isScorikaApi = request.url.host.equals("hamrahang.ir", ignoreCase = true)

        return try {
            val response = chain.proceed(request)
            if (isScorikaApi && response.code < 500) {
                // A non-server-error response proves the API endpoint is responding.
                NetworkEvents.reportApiAvailable()
            } else if (isScorikaApi) {
                NetworkEvents.reportApiUnavailable()
            }
            response
        } catch (error: IOException) {
            if (isScorikaApi) {
                NetworkEvents.reportApiUnavailable()
            }
            if (error is SocketTimeoutException) {
                NetworkEvents.reportTimeout()
            }
            throw error
        }
    }
}
