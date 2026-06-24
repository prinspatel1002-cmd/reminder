package com.example.remainder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ViewReminderActivity : AppCompatActivity() {

    var id: Int = -1
    var title: String = ""
    var datetime: String = ""
    var priority: String = ""
    var description: String = ""
    var repeatType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_reminder)

        // 🔥 Views
        val txtTitle = findViewById<TextView>(R.id.txtTitle)
        val txtDateTime = findViewById<TextView>(R.id.txtDateTime)
        val txtPriority = findViewById<TextView>(R.id.txtPriority)
        val txtDescription = findViewById<TextView>(R.id.txtDescription)
        val btnEdit = findViewById<Button>(R.id.btnEdit)

        // 🔥 Get Data
        id = intent.getIntExtra("id", -1)
        title = intent.getStringExtra("title") ?: ""
        datetime = intent.getStringExtra("datetime") ?: ""
        priority = intent.getStringExtra("priority") ?: ""
        description = intent.getStringExtra("description") ?: ""
        repeatType = intent.getStringExtra("repeatType") ?: ""

        // 🔥 Set Data
        txtTitle.text = title
        txtDateTime.text = datetime
        txtPriority.text = "Priority: $priority"
        txtDescription.text = description

        // 🔥 DEBUG (important)
        // Toast.makeText(this, "ID: $id", Toast.LENGTH_SHORT).show()

        // 🔥 EDIT BUTTON
        btnEdit.setOnClickListener {

            val editIntent = Intent(this, AddReminderActivity::class.java)

            editIntent.putExtra("id", id)
            editIntent.putExtra("title", title)
            editIntent.putExtra("datetime", datetime)
            editIntent.putExtra("priority", priority)
            editIntent.putExtra("description", description)
            editIntent.putExtra("repeatType", repeatType) // 🔥 IMPORTANT

            startActivity(editIntent)
        }
    }

    // 🔥 Refresh after edit
    override fun onResume() {
        super.onResume()

        // optional (best practice)
        // finish() करके MainActivity से reload करवा सकते हो
    }
}