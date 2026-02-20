package com.example.todoapp.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.data.TagRepository
import com.example.todoapp.data.Task
import com.example.todoapp.databinding.ItemTaskBinding
import com.google.android.material.chip.Chip

class TaskAdapter(
    private var isRussian: Boolean,
    private val tagRepo: TagRepository,
    private val onToggleComplete: (Task) -> Unit,
    private val onItemClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DIFF_CALLBACK) {

    fun updateLanguage(isRu: Boolean) {
        isRussian = isRu
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.tvTaskTitle.text = task.title
            if (task.isCompleted) {
                binding.tvTaskTitle.paintFlags =
                    binding.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTaskTitle.alpha = 0.5f
                binding.root.alpha = 0.7f
            } else {
                binding.tvTaskTitle.paintFlags =
                    binding.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTaskTitle.alpha = 1f
                binding.root.alpha = 1f
            }

            binding.checkboxComplete.isChecked = task.isCompleted
            binding.checkboxComplete.setOnClickListener {
                onToggleComplete(task)
            }

            binding.chipGroupTags.removeAllViews()
            tagRepo.getTagsByIds(task.tagIds).forEach { tag ->
                val chip = Chip(binding.root.context).apply {
                    text = tag.getDisplayName(isRussian)
                    isClickable = false
                    isFocusable = false
                    chipStrokeWidth = 0f
                    setChipBackgroundColor(
                        android.content.res.ColorStateList.valueOf(
                            tag.color and 0x55FFFFFF.toInt() or 0x33000000
                        )
                    )
                    setTextColor(tag.color)
                    textSize = 10f
                    chipMinHeight = 56f
                }
                binding.chipGroupTags.addView(chip)
            }

            binding.root.setOnClickListener { onItemClick(task) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
        }
    }
}
