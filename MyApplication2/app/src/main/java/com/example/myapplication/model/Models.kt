package com.example.myapplication.model

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = ""
)

data class Project(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val createdDate: Timestamp = Timestamp.now(),
    val ownerId: String = ""
)

data class Task(
    val id: String = "",
    val projectId: String = "",
    val title: String = "",
    val deadline: Timestamp? = null,
    val priority: String = "Medium", // High, Medium, Low
    val isCompleted: Boolean = false,
    val createdDate: Timestamp = Timestamp.now()
)
