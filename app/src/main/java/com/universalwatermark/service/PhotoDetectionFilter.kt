package com.universalwatermark.service

data class MediaCandidate(
    val id: Long,
    val relativePath: String?,
    val legacyDataPath: String?,
    val isPending: Int = 0,
    val isTrashed: Int = 0
)

data class FolderFilterConfig(
    val monitorAllFolders: Boolean = false,
    val monitoredFolders: Set<String> = setOf("DCIM/Camera")
)

object PhotoDetectionFilter {

    fun shouldProcess(candidate: MediaCandidate, config: FolderFilterConfig): Boolean {
        if (candidate.isPending != 0 || candidate.isTrashed != 0) return false

        val normalizedPath = normalizeFolderPath(candidate)
        if (normalizedPath.contains("universalwatermark", ignoreCase = true)) {
            return false
        }
        val legacyPath = candidate.legacyDataPath ?: ""
        if (legacyPath.contains("universalwatermark", ignoreCase = true)) {
            return false
        }

        if (config.monitorAllFolders) return true

        val normalizedTargets = config.monitoredFolders
            .map { trimSlashes(it) }
            .filter { it.isNotBlank() }

        if (normalizedTargets.isEmpty()) return false

        return normalizedTargets.any { target ->
            normalizedPath.equals(target, ignoreCase = true) ||
                normalizedPath.startsWith("$target/", ignoreCase = true) ||
                normalizedPath.contains("/$target/", ignoreCase = true) ||
                normalizedPath.endsWith("/$target", ignoreCase = true)
        }
    }

    internal fun normalizeFolderPath(candidate: MediaCandidate): String {
        val rel = candidate.relativePath?.let { trimSlashes(it) }
        if (!rel.isNullOrBlank()) return rel

        val data = candidate.legacyDataPath?.replace('\\', '/') ?: return ""
        val lastSlash = data.lastIndexOf('/')
        val dir = if (lastSlash > 0) data.substring(0, lastSlash) else data
        return trimSlashes(dir)
    }

    private fun trimSlashes(path: String): String {
        return path.replace('\\', '/').trim().trim('/')
    }
}
