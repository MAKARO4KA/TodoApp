package com.example.todoapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todoapp.R
import com.example.todoapp.data.AppPreferences
import com.example.todoapp.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: TaskViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupRecyclerView()
        setupFilterChips()
        setupFab()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            isRussian = viewModel.isRussian.value ?: false,
            tagRepo = viewModel.tagRepo,
            onToggleComplete = { task -> viewModel.toggleCompletion(task) },
            onItemClick = { task ->
                val intent = Intent(this, TaskDetailActivity::class.java)
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.id)
                startActivity(intent)
            }
        )

        binding.recyclerView.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        val swipeHelper = ItemTouchHelper(SwipeToDeleteCallback(taskAdapter) { task ->
            viewModel.deleteTask(task)
            Snackbar.make(binding.root, getString(R.string.task_deleted), Snackbar.LENGTH_LONG)
                .setAction(getString(R.string.undo)) {
                    viewModel.addTask(task.title, task.tagIds)
                }
                .show()
        })
        swipeHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun setupFilterChips() {
        binding.chipFilter.setOnClickListener { showFilterDialog() }
        binding.chipClearFilter.setOnClickListener { viewModel.clearFilters() }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TaskDetailActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.filteredTasks.observe(this) { tasks ->
            taskAdapter.submitList(tasks)
            binding.emptyView.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.filterTagIds.observe(this) { filters ->
            val count = filters.size
            binding.chipFilter.text = if (count == 0) getString(R.string.filter)
            else getString(R.string.filter_active, count)
            binding.chipFilter.isChecked = count > 0
            binding.chipClearFilter.visibility = if (count > 0) View.VISIBLE else View.GONE
        }

        viewModel.isRussian.observe(this) { isRu ->
            taskAdapter.updateLanguage(isRu)
        }
    }

    private fun showFilterDialog() {
        val allTags = viewModel.tagRepo.getAllTags()
        val isRu = viewModel.isRussian.value ?: false
        val tagNames = allTags.map { it.getDisplayName(isRu) }.toTypedArray()
        val currentFilters = viewModel.filterTagIds.value ?: emptySet()
        val checked = BooleanArray(allTags.size) { allTags[it].id in currentFilters }

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.filter_by_tags))
            .setMultiChoiceItems(tagNames, checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton(getString(R.string.apply)) { _, _ ->
                val selected = allTags.filterIndexed { i, _ -> checked[i] }.map { it.id }.toSet()
                val toRemove = (viewModel.filterTagIds.value ?: emptySet()) - selected
                val toAdd = selected - (viewModel.filterTagIds.value ?: emptySet())
                toRemove.forEach { viewModel.toggleFilter(it) }
                toAdd.forEach { viewModel.toggleFilter(it) }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .setNeutralButton(getString(R.string.clear_all)) { _, _ ->
                viewModel.clearFilters()
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sort -> { showSortDialog(); true }
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showSortDialog() {
        val sortOptions = arrayOf(
            getString(R.string.sort_date_desc),
            getString(R.string.sort_date_asc),
            getString(R.string.sort_alpha_asc),
            getString(R.string.sort_alpha_desc),
            getString(R.string.sort_importance),
            getString(R.string.sort_urgency)
        )
        val sortValues = arrayOf(
            AppPreferences.SORT_DATE_DESC,
            AppPreferences.SORT_DATE_ASC,
            AppPreferences.SORT_ALPHA_ASC,
            AppPreferences.SORT_ALPHA_DESC,
            AppPreferences.SORT_IMPORTANCE,
            AppPreferences.SORT_URGENCY
        )
        val current = sortValues.indexOf(viewModel.sortOrder.value ?: AppPreferences.SORT_DATE_DESC)
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.sort_by))
            .setSingleChoiceItems(sortOptions, current) { dialog, which ->
                viewModel.setSortOrder(sortValues[which])
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshLanguage()
    }
}
