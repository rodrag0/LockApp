package com.example.brokeguard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppListAdapter(
    private val apps: List<AppInfo>,
    private val initiallySelected: Set<String>,
    private val onCheckedChange: (String, Boolean) -> Unit
) : RecyclerView.Adapter<AppListAdapter.ViewHolder>() {

    private val selected = initiallySelected.toMutableSet()

    inner class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.appIcon)
        val name: TextView = v.findViewById(R.id.appName)
        val check: CheckBox = v.findViewById(R.id.appCheck)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = apps[position]
        holder.icon.setImageDrawable(app.icon)
        holder.name.text = app.name
        holder.check.isChecked = selected.contains(app.packageName)

        holder.check.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selected.add(app.packageName) else selected.remove(app.packageName)
            onCheckedChange(app.packageName, isChecked)
        }
    }

    override fun getItemCount() = apps.size

    fun setAllChecked(checked: Boolean) {
        selected.clear()
        if (checked) selected.addAll(apps.map { it.packageName })
        notifyDataSetChanged()
    }

    fun getSelectedApps() = selected.toList()
}
