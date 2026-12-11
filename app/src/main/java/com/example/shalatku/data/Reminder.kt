package com.example.shalatku.data

// Stage 1: one item from jsonplaceholder.typicode.com/todos
data class Reminder(
    val userId: Int,
    val id: Int,
    val title: String,
    val completed: Boolean
)
