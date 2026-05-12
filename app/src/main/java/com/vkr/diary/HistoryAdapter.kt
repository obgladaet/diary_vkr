package com.vkr.diary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vkr.diary.data.HealthRecord
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(
    private val list: MutableList<HealthRecord>,
    private val onDelete: (HealthRecord) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val timestamp: TextView = itemView.findViewById(R.id.textView2)
        val numbermood: TextView = itemView.findViewById(R.id.numberMood)
        val numberactivity: TextView = itemView.findViewById(R.id.numberActicity)
        val numbersleep: TextView = itemView.findViewById(R.id.numberSleep)
        val textBloodPressure: TextView = itemView.findViewById(R.id.textBloodPressure)
        val textsymptoms: TextView = itemView.findViewById(R.id.textSymptoms)
        val textnotes: TextView = itemView.findViewById(R.id.textNotes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.history_item, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = list[position]
        val sdf = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("ru"))
        holder.timestamp.text = sdf.format(Date(item.timestamp))
        holder.numbermood.text = item.mood_level.toString()
        holder.numberactivity.text = item.activity_score.toString()
        holder.numbersleep.text = item.sleep_hours.toString()
        holder.textBloodPressure.text = if (item.blood_pressure.isNotEmpty()) item.blood_pressure else "—"
        holder.textsymptoms.text = item.symptoms.ifEmpty { "—" }
        holder.textnotes.text = item.note.ifEmpty { "—" }
    }

    override fun getItemCount() = list.size

    fun getItem(position: Int): HealthRecord = list[position]

    fun updateList(newList: List<HealthRecord>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun deleteItem(position: Int) {
        val record = list[position]
        list.removeAt(position)
        notifyItemRemoved(position)
        onDelete(record)
    }
}
