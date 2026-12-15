package com.universalwatermark.service

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class PhotoContentObserver(
    private val context: Context,
    private val scope: CoroutineScope,
    private val filterConfigProvider: suspend () -> FolderFilterConfig,
    private val onNewPhotoDetected: (Uri) -> Unit
) : ContentObserver(Handler(Looper.getMainLooper())) {

    private val queryMutex = Mutex()
    private var lastSeenId: Long = -1L
    private val pendingIds = LinkedHashSet<Long>()

    fun initializeBaseline() {
        scope.launch {
            queryMutex.withLock {
                if (lastSeenId == -1L) {
                    lastSeenId = queryMaxMediaId()
                }
            }
        }
    }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)

        scope.launch {
            queryMutex.withLock {
                if (lastSeenId == -1L) {
                    lastSeenId = queryMaxMediaId()
                    return@withLock
                }

                val filterConfig = filterConfigProvider()
                val candidates = queryNewOrPendingCandidates()
                for (candidate in candidates) {
                    if (candidate.id > lastSeenId) {
                        lastSeenId = candidate.id
                    }
                    if (candidate.isPending != 0) {
                        if (pendingIds.size >= MAX_PENDING_IDS) {
                            val oldest = pendingIds.firstOrNull()
                            if (oldest != null) pendingIds.remove(oldest)
                        }
                        pendingIds.add(candidate.id)
                        continue
                    }

                    pendingIds.remove(candidate.id)
                    if (PhotoDetectionFilter.shouldProcess(candidate, filterConfig)) {
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            candidate.id
                        )
                        onNewPhotoDetected(contentUri)
                    }
                }
            }
        }
    }

    private fun queryMaxMediaId(): Long {
        val projection = arrayOf(MediaStore.Images.Media._ID)
        val sortOrder = "${MediaStore.Images.Media._ID} DESC"
        return try {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID))
                } else {
                    0L
                }
            } ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    private fun queryNewOrPendingCandidates(): List<MediaCandidate> {
        val projection = buildList {
            add(MediaStore.Images.Media._ID)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Images.Media.RELATIVE_PATH)
                add(MediaStore.Images.Media.IS_PENDING)
            } else {
                @Suppress("DEPRECATION")
                add(MediaStore.Images.Media.DATA)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                add(MediaStore.Images.Media.IS_TRASHED)
            }
        }.toTypedArray()

        val selection: String
        val selectionArgs: Array<String>
        if (pendingIds.isNotEmpty()) {
            val placeholders = pendingIds.joinToString(",") { "?" }
            selection = "${MediaStore.Images.Media._ID} > ? OR ${MediaStore.Images.Media._ID} IN ($placeholders)"
            selectionArgs = arrayOf(lastSeenId.toString()) + pendingIds.map { it.toString() }.toTypedArray()
        } else {
            selection = "${MediaStore.Images.Media._ID} > ?"
            selectionArgs = arrayOf(lastSeenId.toString())
        }

        val sortOrder = "${MediaStore.Images.Media._ID} ASC"
        val results = mutableListOf<MediaCandidate>()

        try {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
                } else -1
                @Suppress("DEPRECATION")
                val dataCol = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Images.Media.DATA)
                } else -1
                val pendingCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Images.Media.IS_PENDING)
                } else -1
                val trashedCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    cursor.getColumnIndex(MediaStore.Images.Media.IS_TRASHED)
                } else -1

                while (cursor.moveToNext()) {
                    results.add(
                        MediaCandidate(
                            id = cursor.getLong(idCol),
                            relativePath = if (relPathCol >= 0) cursor.getString(relPathCol) else null,
                            legacyDataPath = if (dataCol >= 0) cursor.getString(dataCol) else null,
                            isPending = if (pendingCol >= 0) cursor.getInt(pendingCol) else 0,
                            isTrashed = if (trashedCol >= 0) cursor.getInt(trashedCol) else 0
                        )
                    )
                }
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return results
    }

    companion object {
        private const val MAX_PENDING_IDS = 64
    }
}
