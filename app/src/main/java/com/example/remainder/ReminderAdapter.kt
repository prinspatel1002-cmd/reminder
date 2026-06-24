package com.example.remainder

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class ReminderAdapter(var context: Context, var list: ArrayList<ReminderModel>) :
    RecyclerView.Adapter<ReminderAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txtTitle: TextView = itemView.findViewById(R.id.txtTitle)
        var txtDateTime: TextView = itemView.findViewById(R.id.txtDateTime)
        var txtDay: TextView = itemView.findViewById(R.id.txtDay)
        var txtMonth: TextView = itemView.findViewById(R.id.txtMonth)
        var btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_reminder, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = list[position]

        holder.txtTitle.text = model.title
        holder.txtDateTime.text = model.dateTime
        holder.txtDay.text = model.day
        holder.txtMonth.text = model.month

        // 🎨 Priority color
        when (model.priority) {
            "High" -> holder.itemView.setBackgroundColor(Color.parseColor("#FFCDD2"))
            "Medium" -> holder.itemView.setBackgroundColor(Color.parseColor("#FFF9C4"))
            "Low" -> holder.itemView.setBackgroundColor(Color.parseColor("#C8E6C9"))
        }

        // 👁️ OPEN DETAIL SCREEN
        holder.itemView.setOnClickListener {

            val intent = Intent(context, ViewReminderActivity::class.java)

            intent.putExtra("id", model.id);
            intent.putExtra("title", model.title);
            intent.putExtra("datetime", model.dateTime);
            intent.putExtra("priority", model.priority);
            intent.putExtra("description", model.description); // 🔥 ADD THIS
            intent.putExtra("repeatType", model.repeatType);   // 🔥 (optional future use)

            context.startActivity(intent)
        }

        // 🗑️ DELETE
        holder.btnDelete.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {

                val dbHelper = DBHelper(context)
                dbHelper.deleteReminder(list[pos].id)

                list.removeAt(pos)
                notifyItemRemoved(pos)

                Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = list.size
}