package com.example.brokeguard

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AppSelectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_selection)

        val recycler = findViewById<RecyclerView>(R.id.recyclerApps)
        val btnSelectAll = findViewById<Button>(R.id.btnSelectAll)
        val btnSelectNone = findViewById<Button>(R.id.btnSelectNone)

        val prefs = Prefs(this)
        val apps = AppUtils.getInstalledApps(this)
        val adapter = AppListAdapter(apps, prefs.getLockedApps()) { pkg, isChecked ->
            prefs.setAppLocked(pkg, isChecked)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        btnSelectAll.setOnClickListener { adapter.setAllChecked(true) }
        btnSelectNone.setOnClickListener { adapter.setAllChecked(false) }
    }
}
