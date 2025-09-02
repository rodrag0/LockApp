package com.example.brokeguard
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.view.*
import android.widget.Button

object LockOverlay {
    private var view: View? = null

    fun show(ctx: Context) {
        if (view != null) return
        val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, // ✅ Always available
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        val v = LayoutInflater.from(ctx).inflate(R.layout.view_lock, null).apply {
            findViewById<Button>(R.id.btnQr).setOnClickListener {
                ctx.startActivity(Intent(ctx, QrScanActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            findViewById<Button>(R.id.btnNfc).setOnClickListener {
                ctx.startActivity(Intent(ctx, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
        wm.addView(v, params)
        view = v
    }

    fun hide(ctx: Context) {
        val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        view?.let { wm.removeView(it) }
        view = null
    }
}
