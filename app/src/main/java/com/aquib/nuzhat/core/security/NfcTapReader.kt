package com.aquib.nuzhat.core.security

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.util.Log
import android.widget.Toast

/**
 * Foreground NFC reader-mode helper. When an NDEF text tag is tapped while Nuzhat is
 * open, the text is saved as the last NFC tag and copied to the clipboard so it can be
 * used by the assistant (READ_LAST_NFC_TAG).
 */
class NfcTapReader(private val activity: Activity) {

    private val adapter: NfcAdapter? by lazy { NfcAdapter.getDefaultAdapter(activity) }
    private var readerEnabled = false

    fun enable() {
        val nfc = adapter ?: return
        if (readerEnabled) return
        try {
            val flags = NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V
            nfc.enableReaderMode(
                activity,
                NfcAdapter.ReaderCallback { tag -> handleTag(tag) },
                flags,
                Bundle()
            )
            readerEnabled = true
        } catch (error: Exception) {
            Log.e(TAG, "NFC reader mode could not start: ${error.message}")
        }
    }

    fun disable() {
        val nfc = adapter ?: return
        if (!readerEnabled) return
        try {
            nfc.disableReaderMode(activity)
        } catch (error: Exception) {
            Log.e(TAG, "NFC reader mode could not stop: ${error.message}")
        }
        readerEnabled = false
    }

    private fun handleTag(tag: Tag) {
        Thread {
            val text = try {
                val ndef = android.nfc.tech.Ndef.get(tag) ?: return@Thread
                ndef.connect()
                try {
                    extractText(ndef.ndefMessage)
                } finally {
                    runCatching { ndef.close() }
                }
            } catch (error: Exception) {
                Log.e(TAG, "NFC read failed: ${error.message}")
                null
            }
            if (text.isNullOrBlank()) return@Thread
            AppLockPreferences(activity).lastNfcText = text
            activity.runOnUiThread {
                try {
                    val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Nuzhat NFC tag", text))
                    Toast.makeText(activity, "NFC tag read and copied", Toast.LENGTH_SHORT).show()
                } catch (error: Exception) {
                    Log.e(TAG, "NFC clipboard failed: ${error.message}")
                }
            }
        }.start()
    }

    private fun extractText(message: NdefMessage?): String? {
        val records = message?.records ?: return null
        for (record in records) {
            if (record.tnf == NdefRecord.TNF_WELL_KNOWN &&
                record.type.contentEquals(NdefRecord.RTD_TEXT)
            ) {
                val payload = record.payload
                if (payload.isEmpty()) continue
                val status = payload[0].toInt() and 0xFF
                val languageLength = status and 0x3F
                val textOffset = 1 + languageLength
                if (textOffset in 0 until payload.size) {
                    val encoding = if ((status and 0x80) == 0) Charsets.UTF_8 else Charsets.UTF_16
                    return String(payload, textOffset, payload.size - textOffset, encoding)
                }
            }
        }
        return null
    }

    private companion object {
        const val TAG = "NfcTapReader"
    }
}
