package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.Project
import com.example.myapplication.model.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProjectViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val userId get() = auth.currentUser?.uid ?: ""

    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun fetchProjects() {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            _loading.value = true
            try {
                val snapshot = db.collection("projects")
                    .whereEqualTo("ownerId", userId)
                    .orderBy("createdDate", Query.Direction.DESCENDING)
                    .get().await()
                _projects.value = snapshot.toObjects(Project::class.java)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _loading.value = false
            }
        }
    }

    fun addProject(name: String, description: String) {
        val project = Project(
            id = db.collection("projects").document().id,
            name = name,
            description = description,
            ownerId = userId
        )
        viewModelScope.launch {
            db.collection("projects").document(project.id).set(project).await()
            fetchProjects()
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            db.collection("projects").document(projectId).delete().await()
            fetchProjects()
        }
    }

    fun fetchTasks(projectId: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val snapshot = db.collection("tasks")
                    .whereEqualTo("projectId", projectId)
                    .orderBy("createdDate", Query.Direction.ASCENDING)
                    .get().await()
                _tasks.value = snapshot.toObjects(Task::class.java)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _loading.value = false
            }
        }
    }

    fun addTask(projectId: String, title: String, priority: String) {
        val task = Task(
            id = db.collection("tasks").document().id,
            projectId = projectId,
            title = title,
            priority = priority
        )
        viewModelScope.launch {
            db.collection("tasks").document(task.id).set(task).await()
            fetchTasks(projectId)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            db.collection("tasks").document(task.id).set(task).await()
            fetchTasks(task.projectId)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            db.collection("tasks").document(task.id).delete().await()
            fetchTasks(task.projectId)
        }
    }
}
