package com.yoonie.k9healthlog.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yoonie.k9healthlog.R
import com.yoonie.k9healthlog.data.HealthEvent

class HealthEventAdapter(
    private var events: MutableList<HealthEvent>,
    private val onEdit: (HealthEvent) -> Unit,
    private val onDelete: (HealthEvent) -> Unit
) : RecyclerView.Adapter<HealthEventAdapter.EventViewHolder>() {

    inner class EventViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvTitle: TextView       = v.findViewById(R.id.tvTitle)
        val tvDescription: TextView = v.findViewById(R.id.tvDescription)
        val tvCategory: TextView    = v.findViewById(R.id.tvCategory)
        val tvDate: TextView        = v.findViewById(R.id.tvDate)
        val tvStatus: TextView      = v.findViewById(R.id.tvStatus)
        val btnEdit: ImageButton    = v.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton  = v.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        EventViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_health_event, parent, false)
        )

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        holder.tvTitle.text       = event.title
        holder.tvDescription.text = event.description
        holder.tvCategory.text    = event.category
        holder.tvDate.text        = "📅 ${event.date}"
        holder.tvStatus.text      = "● ${event.status}"

        val badgeColor = when (event.category) {
            "Médico"   -> "#E53935"
            "Dieta"    -> "#43A047"
            "Síntomas" -> "#FB8C00"
            else       -> "#757575"
        }
        holder.tvCategory.backgroundTintList =
            ColorStateList.valueOf(Color.parseColor(badgeColor))

        holder.btnEdit.setOnClickListener   { onEdit(event) }
        holder.btnDelete.setOnClickListener { onDelete(event) }
    }

    override fun getItemCount() = events.size

    fun updateList(newList: List<HealthEvent>) {
        events.clear()
        events.addAll(newList)
        notifyDataSetChanged()
    }
}