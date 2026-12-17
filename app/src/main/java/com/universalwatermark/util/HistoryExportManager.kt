package com.universalwatermark.util

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.universalwatermark.data.local.db.entity.WatermarkHistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object HistoryExportManager {

    private fun exportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }

    private fun timestampSlug(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    suspend fun exportPdf(context: Context, items: List<WatermarkHistoryEntity>): File? =
        withContext(Dispatchers.IO) {
            if (items.isEmpty()) return@withContext null
            val outFile = File(exportsDir(context), "watermark_report_${timestampSlug()}.pdf")
            val doc = PdfDocument()
            val titlePaint = Paint().apply {
                color = Color.BLACK
                textSize = 16f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 11f
                isAntiAlias = true
            }
            val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

            try {
                items.forEachIndexed { index, item ->
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, index + 1).create()
                    val page = doc.startPage(pageInfo)
                    val canvas: Canvas = page.canvas
                    canvas.drawColor(Color.WHITE)

                    canvas.drawText("Universal Watermark Report (${index + 1}/${items.size})", 36f, 44f, titlePaint)
                    canvas.drawText("Status: ${item.status}   Date: ${dateFmt.format(Date(item.processedAt))}", 36f, 66f, bodyPaint)

                    val bitmap = runCatching {
                        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(Uri.parse(item.watermarkedUri))?.use {
                            BitmapFactory.decodeStream(it, null, opts)
                        }
                        val sample = maxOf(1, maxOf(opts.outWidth, opts.outHeight) / 1024)
                        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                        context.contentResolver.openInputStream(Uri.parse(item.watermarkedUri))?.use {
                            BitmapFactory.decodeStream(it, null, decodeOpts)
                        }
                    }.getOrNull()

                    var nextY = 92f
                    if (bitmap != null) {
                        val maxW = 523f
                        val maxH = 520f
                        val scale = minOf(maxW / bitmap.width, maxH / bitmap.height)
                        val drawW = bitmap.width * scale
                        val drawH = bitmap.height * scale
                        val left = (595f - drawW) / 2f
                        canvas.drawBitmap(bitmap, null, RectF(left, nextY, left + drawW, nextY + drawH), null)
                        bitmap.recycle()
                        nextY += drawH + 24f
                    }

                    val meta = item.metadataJson.take(900)
                    meta.chunked(85).take(8).forEach { line ->
                        canvas.drawText(line, 36f, nextY, bodyPaint)
                        nextY += 16f
                    }

                    doc.finishPage(page)
                }
                FileOutputStream(outFile).use { doc.writeTo(it) }
                outFile
            } catch (_: Exception) {
                outFile.delete()
                null
            } finally {
                doc.close()
            }
        }

    suspend fun exportZip(context: Context, items: List<WatermarkHistoryEntity>): File? =
        withContext(Dispatchers.IO) {
            if (items.isEmpty()) return@withContext null
            val outFile = File(exportsDir(context), "watermark_export_${timestampSlug()}.zip")
            try {
                val manifest = JSONArray()
                ZipOutputStream(FileOutputStream(outFile)).use { zos ->
                    items.forEachIndexed { index, item ->
                        val entryName = "photo_${index + 1}_${item.id}.jpg"
                        val entry = JSONObject()
                            .put("id", item.id)
                            .put("file", entryName)
                            .put("status", item.status)
                            .put("processedAt", item.processedAt)
                            .put("metadata", item.metadataJson)
                        manifest.put(entry)

                        if (item.watermarkedUri.isNotBlank()) {
                            runCatching {
                                context.contentResolver.openInputStream(Uri.parse(item.watermarkedUri))?.use { input ->
                                    zos.putNextEntry(ZipEntry(entryName))
                                    input.copyTo(zos, bufferSize = 16384)
                                    zos.closeEntry()
                                }
                            }
                        }
                    }
                    zos.putNextEntry(ZipEntry("manifest.json"))
                    zos.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
                outFile
            } catch (_: Exception) {
                outFile.delete()
                null
            }
        }

    fun shareExportFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, file.name).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
