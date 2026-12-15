package com.universalwatermark.engine.crypto

import java.io.BufferedInputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.Base64

/**
 * Computes a deterministic SHA-256 hash over a JPEG stream while skipping APP1 (0xFFE1)
 * EXIF/XMP metadata segments so that writing or updating EXIF tags afterward does not
 * invalidate the pixel/image payload digest.
 */
object JpegPayloadHasher {

    private const val MARKER_PREFIX = 0xFF
    private const val MARKER_SOI = 0xD8
    private const val MARKER_EOI = 0xD9
    private const val MARKER_SOS = 0xDA
    private const val MARKER_APP1 = 0xE1
    private const val MARKER_RST0 = 0xD0
    private const val MARKER_RST7 = 0xD7
    private const val MARKER_TEM = 0x01

    fun hashNonApp1(inputStream: InputStream): String {
        val buffered = BufferedInputStream(inputStream, 16 * 1024)
        val digest = MessageDigest.getInstance("SHA-256")

        val b0 = buffered.read()
        val b1 = buffered.read()
        if (b0 != MARKER_PREFIX || b1 != MARKER_SOI) {
            throw IllegalArgumentException("Not a valid JPEG stream (missing SOI marker)")
        }
        digest.update(b0.toByte())
        digest.update(b1.toByte())

        while (true) {
            var next = buffered.read()
            if (next == -1) break

            // Advance to next marker prefix 0xFF
            while (next != MARKER_PREFIX) {
                digest.update(next.toByte())
                next = buffered.read()
                if (next == -1) break
            }
            if (next == -1) break

            // Consume fill 0xFF bytes
            var marker = buffered.read()
            while (marker == MARKER_PREFIX) {
                marker = buffered.read()
            }
            if (marker == -1) break

            if (marker == MARKER_EOI) {
                digest.update(MARKER_PREFIX.toByte())
                digest.update(marker.toByte())
                break
            }

            if (marker == 0x00 || marker == MARKER_TEM || marker in MARKER_RST0..MARKER_RST7) {
                digest.update(MARKER_PREFIX.toByte())
                digest.update(marker.toByte())
                continue
            }

            val lenHigh = buffered.read()
            val lenLow = buffered.read()
            if (lenHigh == -1 || lenLow == -1) {
                throw IllegalArgumentException("Unexpected EOF reading JPEG segment length")
            }
            val segmentLength = (lenHigh shl 8) or lenLow
            if (segmentLength < 2) {
                throw IllegalArgumentException("Invalid JPEG segment length: $segmentLength")
            }
            val payloadLength = segmentLength - 2

            if (marker == MARKER_APP1) {
                skipFully(buffered, payloadLength.toLong())
                continue
            }

            digest.update(MARKER_PREFIX.toByte())
            digest.update(marker.toByte())
            digest.update(lenHigh.toByte())
            digest.update(lenLow.toByte())
            copyToDigest(buffered, digest, payloadLength)

            if (marker == MARKER_SOS) {
                hashEntropyScanData(buffered, digest)
            }
        }

        return Base64.getEncoder().encodeToString(digest.digest())
    }

    private fun hashEntropyScanData(input: BufferedInputStream, digest: MessageDigest) {
        val buffer = ByteArray(16 * 1024)
        while (true) {
            input.mark(2)
            val b = input.read()
            if (b == -1) return
            if (b != MARKER_PREFIX) {
                digest.update(b.toByte())
                // Fast-path: read chunk until next 0xFF if buffered
                val available = input.available()
                if (available > 0) {
                    val toRead = minOf(available, buffer.size)
                    input.mark(toRead)
                    val readCount = input.read(buffer, 0, toRead)
                    var ffIndex = -1
                    for (i in 0 until readCount) {
                        if ((buffer[i].toInt() and 0xFF) == MARKER_PREFIX) {
                            ffIndex = i
                            break
                        }
                    }
                    if (ffIndex == -1) {
                        digest.update(buffer, 0, readCount)
                    } else {
                        if (ffIndex > 0) {
                            digest.update(buffer, 0, ffIndex)
                        }
                        input.reset()
                        skipFully(input, ffIndex.toLong())
                    }
                }
                continue
            }

            val next = input.read()
            if (next == -1) {
                digest.update(b.toByte())
                return
            }
            if (next == 0x00 || next in MARKER_RST0..MARKER_RST7) {
                digest.update(b.toByte())
                digest.update(next.toByte())
            } else {
                // Reached next non-entropy marker (e.g. EOI or next SOS)
                input.reset()
                return
            }
        }
    }

    private fun copyToDigest(input: InputStream, digest: MessageDigest, totalBytes: Int) {
        val buffer = ByteArray(minOf(16 * 1024, maxOf(1, totalBytes)))
        var remaining = totalBytes
        while (remaining > 0) {
            val read = input.read(buffer, 0, minOf(buffer.size, remaining))
            if (read == -1) {
                throw IllegalArgumentException("Unexpected EOF inside JPEG segment")
            }
            digest.update(buffer, 0, read)
            remaining -= read
        }
    }

    private fun skipFully(input: InputStream, totalBytes: Long) {
        var remaining = totalBytes
        val scratch = ByteArray(minOf(8192L, maxOf(1L, totalBytes)).toInt())
        while (remaining > 0) {
            val skipped = input.skip(remaining)
            if (skipped > 0) {
                remaining -= skipped
            } else {
                val read = input.read(scratch, 0, minOf(scratch.size.toLong(), remaining).toInt())
                if (read == -1) {
                    throw IllegalArgumentException("Unexpected EOF while skipping JPEG APP1 segment")
                }
                remaining -= read
            }
        }
    }
}
