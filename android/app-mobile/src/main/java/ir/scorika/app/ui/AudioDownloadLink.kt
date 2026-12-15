package ir.scorika.app.ui

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

/**
 * Builds the public audio landing-page URL from the relative path exposed as meta.adu.
 * The URL is opened as a web destination, not as an in-app Hamrahang navigation route.
 */
internal object AudioDownloadLink {
    private const val BASE_URL = "https://hamrahang.ir/"
    private val HAMRAHANG_PACKAGES = setOf("ir.hamrahang.app", "ir.hamrahang.tv")

    fun fromRelativePath(relativePath: String?): Uri? {
        val raw = relativePath?.trim()?.takeIf(String::isNotEmpty) ?: return null
        if (raw.startsWith("//")) return null

        val relative = runCatching { Uri.parse(raw) }.getOrNull() ?: return null
        if (relative.scheme != null || relative.authority != null) return null

        val encodedPath = relative.encodedPath
            ?.trimStart('/')
            ?.takeIf(String::isNotEmpty)
            ?: return null
        if (relative.pathSegments.any { it == "." || it == ".." }) return null

        val builder = Uri.parse(BASE_URL)
            .buildUpon()
            .appendEncodedPath(encodedPath)

        relative.queryParameterNames.forEach { name ->
            relative.getQueryParameters(name).forEach { value ->
                builder.appendQueryParameter(name, value)
            }
        }

        return withScorikaSource(builder.build())
    }

    /**
     * Opens the landing page using normal Android link resolution.
     * If Hamrahang itself claims the URL through its verified App Link, route
     * this one navigation to the user's browser instead. Other destination apps
     * remain eligible, so a future landing-page host can open its own app.
     */
    fun openLandingPage(context: Context, uri: Uri) {
        val viewIntent = Intent(Intent.ACTION_VIEW, uri)
            .addCategory(Intent.CATEGORY_BROWSABLE)

        val resolvedPackage = context.packageManager
            .resolveActivity(viewIntent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName

        if (resolvedPackage in HAMRAHANG_PACKAGES) {
            val browserIntent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_APP_BROWSER)
            val browserActivity = context.packageManager
                .resolveActivity(browserIntent, PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo
                ?: throw ActivityNotFoundException("No browser is available")

            viewIntent.component = ComponentName(
                browserActivity.packageName,
                browserActivity.name
            )
        }

        context.startActivity(viewIntent)
    }

    private fun withScorikaSource(uri: Uri): Uri {
        val builder = uri.buildUpon().clearQuery()
        uri.queryParameterNames.forEach { name ->
            if (!name.equals("utm_source", ignoreCase = true)) {
                uri.getQueryParameters(name).forEach { value ->
                    builder.appendQueryParameter(name, value)
                }
            }
        }
        return builder
            .appendQueryParameter("utm_source", "scorika")
            .build()
    }
}
