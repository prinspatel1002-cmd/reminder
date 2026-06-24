package com.example.remainder

data class ReminderModel(
    val id: Int,
    val title: String,
    val dateTime: String,
    val day: String,
    val month: String,
    val priority: String,
    val description: String,
    val repeatType: String ,// 🔥 NEW
    val isCompleted: Int // 🔥 NEW
)
