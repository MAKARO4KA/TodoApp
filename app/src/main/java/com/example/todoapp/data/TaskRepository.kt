package com.example.todoapp.data

import androidx.lifecycle.LiveData
import java.util.Date

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: LiveData<List<Task>> = taskDao.getAllTasks()

    suspend fun getTaskById(id: String): Task? = taskDao.getTaskById(id)

    suspend fun insertTask(task: Task) = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun toggleTaskCompletion(task: Task) {
        taskDao.updateTask(
            task.copy(
                isCompleted = !task.isCompleted,
                completedAt = if (!task.isCompleted) Date() else null
            )
        )
    }
}
