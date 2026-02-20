package com.example.todoapp.ui

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.R
import com.example.todoapp.data.Tag
import com.example.todoapp.data.Task
import com.example.todoapp.databinding.ActivityTaskDetailBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding
    private val viewModel: TaskViewModel by viewModels()
    private var existingTask: Task? = null
    private val selectedTagIds = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val taskId = intent.getStringExtra(EXTRA_TASK_ID)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (taskId != null) {
            supportActionBar?.title = getString(R.string.edit_task)
            loadTask(taskId)
        } else {
            supportActionBar?.title = getString(R.string.new_task)
        }

        refreshTagChips()
        binding.btnSave.setOnClickListener { saveTask() }
        binding.btnSelectTags.setOnClickListener { showTagSelector() }
    }

    private fun loadTask(taskId: String) {
        viewModel.allTasks.observe(this) { tasks ->
            val found = tasks.find { it.id == taskId }
            if (found != null && existingTask == null) {
                existingTask = found
                binding.etTaskTitle.setText(found.title)
                binding.switchCompleted.isChecked = found.isCompleted
                selectedTagIds.clear()
                selectedTagIds.addAll(found.tagIds)
                refreshTagChips()
                invalidateOptionsMenu()
            }
        }
    }

    private fun refreshTagChips() {
        val isRu = viewModel.isRussian.value ?: false
        val allTags = viewModel.tagRepo.getAllTags()

        binding.chipGroupSelectedTags.removeAllViews()

        selectedTagIds
            .mapNotNull { id -> allTags.find { it.id == id } }
            .forEach { tag ->
                val chip = Chip(this).apply {
                    text = tag.getDisplayName(isRu)
                    isCloseIconVisible = true
                    isCheckable = false
                    setChipBackgroundColor(
                        android.content.res.ColorStateList.valueOf(tag.color)
                    )
                    setTextColor(0xFFFFFFFF.toInt())
                    setOnCloseIconClickListener {
                        selectedTagIds.remove(tag.id)
                        refreshTagChips()
                    }
                }
                binding.chipGroupSelectedTags.addView(chip)
            }

        binding.tvNoTagsHint.visibility =
            if (selectedTagIds.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showTagSelector() {
        val allTags = viewModel.tagRepo.getAllTags()
        val isRu = viewModel.isRussian.value ?: false

        val groupedTags = Tag.GROUP_ORDER.mapNotNull { group ->
            val tagsInGroup = allTags.filter { it.group == group }
            if (tagsInGroup.isEmpty()) null else group to tagsInGroup
        }

        val tagNames = mutableListOf<String>()
        val tagIds = mutableListOf<String>()

        groupedTags.forEach { (_, tags) ->
            tags.forEach { tag ->
                tagNames.add(tag.getDisplayName(isRu))
                tagIds.add(tag.id)
            }
        }

        val checked = BooleanArray(tagIds.size) { tagIds[it] in selectedTagIds }

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.select_tags))
            .setMultiChoiceItems(tagNames.toTypedArray(), checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton(getString(R.string.apply)) { _, _ ->
                selectedTagIds.clear()
                tagIds.forEachIndexed { i, id -> if (checked[i]) selectedTagIds.add(id) }
                refreshTagChips()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun saveTask() {
        val title = binding.etTaskTitle.text?.toString()?.trim()
        if (title.isNullOrEmpty()) {
            binding.tilTaskTitle.error = getString(R.string.error_empty_title)
            return
        }
        binding.tilTaskTitle.error = null

        val tagIds = selectedTagIds.toList()
        val isCompleted = binding.switchCompleted.isChecked

        if (existingTask != null) {
            viewModel.updateTask(
                existingTask!!.copy(
                    title = title,
                    tagIds = tagIds,
                    isCompleted = isCompleted
                )
            )
        } else {
            viewModel.addTask(title, tagIds)
        }
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (existingTask != null) {
            menuInflater.inflate(R.menu.menu_task_detail, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
            R.id.action_delete -> { confirmDelete(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.delete_task))
            .setMessage(getString(R.string.delete_task_confirm))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                existingTask?.let { viewModel.deleteTask(it) }
                finish()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
