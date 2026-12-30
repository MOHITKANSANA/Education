package com.example.util

object GoogleDriveUtils {

    private val DRIVE_FILE_PATTERNS = listOf(
        Regex("""drive\.google\.com/file/d/([a-zA-Z0-9_-]+)"""),
        Regex("""drive\.google\.com/open\?[^#]*id=([a-zA-Z0-9_-]+)"""),
        Regex("""drive\.google\.com/uc\?[^#]*id=([a-zA-Z0-9_-]+)"""),
        Regex("""docs\.google\.com/file/d/([a-zA-Z0-9_-]+)"""),
        Regex("""docs\.google\.com/document/d/([a-zA-Z0-9_-]+)""")
    )

    fun extractDriveFileId(rawUrl: String): String? {
        val url = rawUrl.trim()
        if (url.isBlank()) return null
        for (pattern in DRIVE_FILE_PATTERNS) {
            val match = pattern.find(url)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun isGoogleDriveUrl(rawUrl: String): Boolean =
        rawUrl.contains("drive.google.com", ignoreCase = true) ||
            rawUrl.contains("docs.google.com", ignoreCase = true)

    fun hasRemotePdf(rawUrl: String): Boolean {
        val url = rawUrl.trim()
        return url.startsWith("http://", ignoreCase = true) ||
            url.startsWith("https://", ignoreCase = true)
    }

    /**
     * Converts any Google Drive share link or PDF URL into a clean, watermark-free
     * embedded preview URL suitable for in-app WebView display directly beneath video.
     */
    fun toEmbedPdfUrl(rawUrl: String): String? {
        val url = rawUrl.trim()
        if (!hasRemotePdf(url)) return null
        val driveId = extractDriveFileId(url)
        return when {
            driveId != null -> "https://drive.google.com/file/d/$driveId/preview"
            url.endsWith(".pdf", ignoreCase = true) ->
                "https://docs.google.com/gview?embedded=true&url=${java.net.URLEncoder.encode(url, "UTF-8")}"
            else -> url
        }
    }

    fun toCleanOpenUrl(rawUrl: String): String? {
        val url = rawUrl.trim()
        if (!hasRemotePdf(url)) return null
        val driveId = extractDriveFileId(url)
        return if (driveId != null) "https://drive.google.com/file/d/$driveId/view?usp=sharing" else url
    }
}
