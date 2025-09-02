package com.example.brokeguard

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var nfcAdapter: android.nfc.NfcAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnSelectApps = findViewById<Button>(R.id.btnSelectApps)
        btnSelectApps.setOnClickListener {
            startActivity(Intent(this, AppSelectionActivity::class.java))
        }

        nfcAdapter = android.nfc.NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            showMsg("⚠️ NFC not available on this device.")
        }

        val btnOverlay = findViewById<Button>(R.id.btnOverlay)
        val btnAccessibility = findViewById<Button>(R.id.btnAccessibility)
        val btnSetPhrase = findViewById<Button>(R.id.btnSetPhrase)
        val btnScanQr = findViewById<Button>(R.id.btnScanQr)
        val btnTestLock = findViewById<Button>(R.id.btnTestLock)

        btnOverlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            } else showMsg("Overlay permission already granted.")
        }

        btnAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnSetPhrase.setOnClickListener {
            val input = android.widget.EditText(this).apply {
                setText(Prefs(this@MainActivity).phrase)
            }
            AlertDialog.Builder(this)
                .setTitle("Unlock phrase")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    Prefs(this@MainActivity).phrase = input.text.toString()
                    showMsg("Saved.")
                }.setNegativeButton("Cancel", null).show()
        }

        btnTestLock.setOnClickListener { LockOverlay.show(this) }
        btnScanQr.setOnClickListener {
            startActivity(Intent(this, QrScanActivity::class.java))
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        val msgs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayExtra(
                android.nfc.NfcAdapter.EXTRA_NDEF_MESSAGES,
                android.nfc.NdefMessage::class.java
            )
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayExtra(android.nfc.NfcAdapter.EXTRA_NDEF_MESSAGES)
                    as? Array<android.nfc.NdefMessage>
        }

        val text = msgs?.firstOrNull()?.records?.firstOrNull()?.toText() ?: return

        if (UnlockVerifier.isValid(this, text)) {
            UnlockVerifier.grant(this, minutes = 15)
            LockOverlay.hide(this)
            showMsg("Unlocked by NFC.")
        }
    }

    private fun android.nfc.NdefRecord.toText(): String? {
        return try {
            val payload = payload
            val langLen = payload[0].toInt() and 63
            String(payload, 1 + langLen, payload.size - 1 - langLen, charset("UTF-8"))
        } catch (_: Exception) { null }
    }

    private fun showMsg(msg: String) =
        AlertDialog.Builder(this).setMessage(msg).setPositiveButton("OK", null).show()
}
