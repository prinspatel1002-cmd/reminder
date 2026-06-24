package com.example.remainder

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context?) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_NAME (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT," +
                    "datetime TEXT," +
                    "day TEXT," +
                    "month TEXT," +
                    "priority TEXT," +
                    "description TEXT," +
                    "repeatType TEXT," +
                    "isCompleted INTEGER DEFAULT 0" +
                    ")"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // ✅ INSERT
    fun insertReminder(
        title: String,
        datetime: String,
        day: String,
        month: String,
        priority: String,
        description: String,
        repeatType: String
    ) {
        val db = writableDatabase
        val values = ContentValues()

        values.put("title", title)
        values.put("datetime", datetime)
        values.put("day", day)
        values.put("month", month)
        values.put("priority", priority)
        values.put("description", description)
        values.put("repeatType", repeatType)

        // 🔥 ADD THIS
        values.put("isCompleted", 0)

        db.insert(TABLE_NAME, null, values)
        db.close()
    }

    // ✅ UPDATE
    fun updateReminder(
        id: Int,
        title: String?,
        datetime: String?,
        day: String?,
        month: String?,
        priority: String?,
        description: String?,
        repeatType: String?,
        isCompleted: Int // 🔥 ADD THIS PARAM
    ) {
        val db = writableDatabase

        val values = ContentValues()
        values.put("title", title)
        values.put("datetime", datetime)
        values.put("day", day)
        values.put("month", month)
        values.put("priority", priority)
        values.put("description", description)
        values.put("repeatType", repeatType)

        // 🔥 ADD THIS
        values.put("isCompleted", isCompleted)

        db.update(TABLE_NAME, values, "id=?", arrayOf(id.toString()))
        db.close()
    }

    // ✅ DELETE
    fun deleteReminder(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_NAME, "id=?", arrayOf(id.toString()))
        db.close()
    }

    // ✅ GET ALL
    fun getAllReminders(): ArrayList<ReminderModel> {

        val list = ArrayList<ReminderModel>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)

        if (cursor.moveToFirst()) {
            do {

                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val datetime = cursor.getString(cursor.getColumnIndexOrThrow("datetime"))
                val day = cursor.getString(cursor.getColumnIndexOrThrow("day"))
                val month = cursor.getString(cursor.getColumnIndexOrThrow("month"))
                val priority = cursor.getString(cursor.getColumnIndexOrThrow("priority"))
                val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val repeatType = cursor.getString(cursor.getColumnIndexOrThrow("repeatType"))

                // 🔥 ADD THIS
                val isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow("isCompleted"))

                list.add(
                    ReminderModel(
                        id,
                        title,
                        datetime,
                        day,
                        month,
                        priority,
                        description,
                        repeatType,
                        isCompleted // 🔥 ADD THIS
                    )
                )

            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return list
    }

    companion object {
        const val DB_NAME = "ReminderDB"
        const val DB_VERSION = 4 // 🔥 UPDATE VERSION
        const val TABLE_NAME = "reminders"
    }
}