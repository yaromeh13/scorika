package ir.scorika.app.ui

import android.net.Uri

/**
 * Builds the public Hamrahang audio URL from the relative path exposed as meta.adu.
 * This host is intentionally independent of Scorika's API/app base URL.
 */
internal object AudioDownloadLink {
    private const val BASE_URL = "https://hamrahang.ir/"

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
