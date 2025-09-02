package com.example.brokeguard
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.integration.android.IntentIntegrator

class QrScanActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        IntentIntegrator(this).apply {
            setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
            setPrompt("Scan unlock QR")
            setBeepEnabled(false)
            initiateScan()
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null && result.contents != null) {
            if (UnlockVerifier.isValid(this, result.contents!!)) {
                UnlockVerifier.grant(this, minutes = 15)
                LockOverlay.hide(this)
            }
        }
        finish()
        super.onActivityResult(requestCode, resultCode, data)
    }
}
