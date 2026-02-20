package com.example.todoapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.AppPreferences
import com.example.todoapp.data.Tag
import com.example.todoapp.data.TagRepository
import com.example.todoapp.data.Task
import com.example.todoapp.data.TaskRepository
import com.example.todoapp.data.TodoDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val db = TodoDatabase.getDatabase(application)
    private val taskRepo = TaskRepository(db.taskDao())
    val tagRepo = TagRepository(application)
    val prefs = AppPreferences(application)

    val allTasks: LiveData<List<Task>> = taskRepo.allTasks

    private val _filterTagIds = MutableLiveData<Set<String>>(emptySet())
    val filterTagIds: LiveData<Set<String>> = _filterTagIds

    private val _sortOrder = MutableLiveData(prefs.sortOrder)
    val sortOrder: LiveData<String> = _sortOrder

    private val _isRussian = MutableLiveData(isRussianLocale(application))
    val isRussian: LiveData<Boolean> = _isRussian

    val filteredTasks: LiveData<List<Task>> = MediatorLiveData<List<Task>>().apply {
        fun update() {
            val tasks = allTasks.value ?: return
            val filters = _filterTagIds.value ?: emptySet()
            val sort = _sortOrder.value ?: AppPreferences.SORT_DATE_DESC
            val filtered = if (filters.isEmpty()) tasks
            else tasks.filter { task -> filters.all { it in task.tagIds } }
            value = sortTasks(filtered, sort)
        }
        addSource(allTasks) { update() }
        addSource(_filterTagIds) { update() }
        addSource(_sortOrder) { update() }
    }

    private fun sortTasks(tasks: List<Task>, sortOrder: String): List<Task> {
        val importanceOrder = mapOf("critical" to 0, "high" to 1, "medium" to 2, "low" to 3)
        val urgencyOrder = mapOf("on_fire" to 0, "urgent" to 1, "not_urgent" to 2)
        return when (sortOrder) {
            AppPreferences.SORT_DATE_DESC  -> tasks.sortedByDescending { it.createdAt }
            AppPreferences.SORT_DATE_ASC   -> tasks.sortedBy { it.createdAt }
            AppPreferences.SORT_ALPHA_ASC  -> tasks.sortedBy { it.title.lowercase(Locale.getDefault()) }
            AppPreferences.SORT_ALPHA_DESC -> tasks.sortedByDescending { it.title.lowercase(Locale.getDefault()) }
            AppPreferences.SORT_IMPORTANCE -> tasks.sortedBy { task ->
                importanceOrder[task.tagIds.firstOrNull { it in importanceOrder }] ?: 99
            }
            AppPreferences.SORT_URGENCY -> tasks.sortedBy { task ->
                urgencyOrder[task.tagIds.firstOrNull { it in urgencyOrder }] ?: 99
            }
            else -> tasks.sortedByDescending { it.createdAt }
        }
    }

    fun addTask(title: String, tagIds: List<String>) = viewModelScope.launch(Dispatchers.IO) {
        taskRepo.insertTask(Task(title = title, tagIds = tagIds))
    }

    fun updateTask(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        taskRepo.updateTask(task)
    }

    fun deleteTask(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        taskRepo.deleteTask(task)
    }

    fun toggleCompletion(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        taskRepo.toggleTaskCompletion(task)
    }

    fun toggleFilter(tagId: String) {
        val current = _filterTagIds.value?.toMutableSet() ?: mutableSetOf()
        if (tagId in current) current.remove(tagId) else current.add(tagId)
        _filterTagIds.value = current
    }

    fun clearFilters() {
        _filterTagIds.value = emptySet()
    }

    fun setSortOrder(order: String) {
        _sortOrder.value = order
        prefs.sortOrder = order
    }

    fun setLanguage(lang: String) {
        prefs.language = lang
        _isRussian.value = lang == AppPreferences.LANG_RUSSIAN ||
                (lang == AppPreferences.LANG_SYSTEM && isRussianLocale(getApplication()))
    }

    fun refreshLanguage() {
        _isRussian.value = isRussianLocale(getApplication())
    }

    fun addCustomTag(tag: Tag) {
        tagRepo.addCustomTag(tag)
    }

    fun deleteCustomTag(tagId: String) {
        tagRepo.deleteCustomTag(tagId)
    }

    private fun isRussianLocale(app: Application): Boolean {
        return when (prefs.language) {
            AppPreferences.LANG_RUSSIAN -> true
            AppPreferences.LANG_ENGLISH -> false
            else -> app.resources.configuration.locales[0].language == "ru"
        }
    }
}
