package com.example.todoapp.ui

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.R
import com.example.todoapp.data.AppPreferences
import com.example.todoapp.data.Tag
import com.example.todoapp.data.TagGroup
import com.example.todoapp.databinding.ActivitySettingsBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.UUID

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings)

        setupLanguageSelector()
        setupCustomTags()
    }

    private fun setupLanguageSelector() {
        when (viewModel.prefs.language) {
            AppPreferences.LANG_RUSSIAN -> binding.rbLangRussian.isChecked = true
            AppPreferences.LANG_ENGLISH -> binding.rbLangEnglish.isChecked = true
            else -> binding.rbLangSystem.isChecked = true
        }

        binding.rgLanguage.setOnCheckedChangeListener { _, checkedId ->
            val lang = when (checkedId) {
                R.id.rb_lang_russian -> AppPreferences.LANG_RUSSIAN
                R.id.rb_lang_english -> AppPreferences.LANG_ENGLISH
                else -> AppPreferences.LANG_SYSTEM
            }
            viewModel.setLanguage(lang)
        }
    }

    private fun setupCustomTags() {
        refreshCustomTagChips()
        binding.btnAddCustomTag.setOnClickListener { showAddTagDialog() }
    }

    private fun refreshCustomTagChips() {
        binding.chipGroupCustomTags.removeAllViews()
        val isRu = viewModel.isRussian.value ?: false
        val customTags = viewModel.tagRepo.getCustomTags()

        binding.tvNoCustomTags.visibility = if (customTags.isEmpty()) View.VISIBLE else View.GONE

        customTags.forEach { tag ->
            val chip = Chip(this).apply {
                text = tag.getDisplayName(isRu)
                isCloseIconVisible = true
                setChipBackgroundColor(
                    android.content.res.ColorStateList.valueOf(
                        tag.color and 0x55FFFFFF.toInt() or 0x33000000
                    )
                )
                setTextColor(tag.color)
                setOnCloseIconClickListener {
                    confirmDeleteTag(tag.id, tag.getDisplayName(isRu))
                }
            }
            binding.chipGroupCustomTags.addView(chip)
        }
    }

    private fun showAddTagDialog() {
        val isRu = viewModel.isRussian.value ?: false
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_tag, null)
        val etName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_tag_name)
        val spinnerGroup = dialogView.findViewById<android.widget.Spinner>(R.id.spinner_group)
        val sliderHue = dialogView.findViewById<com.google.android.material.slider.Slider>(R.id.slider_hue)

        val groups = listOf(
            TagGroup.READINESS, TagGroup.IMPORTANCE, TagGroup.URGENCY, TagGroup.SPHERE, TagGroup.CUSTOM
        )
        val groupNames = groups.map { group ->
            when (group) {
                TagGroup.READINESS  -> if (isRu) "Готовность" else "Readiness"
                TagGroup.IMPORTANCE -> if (isRu) "Важность" else "Importance"
                TagGroup.URGENCY    -> if (isRu) "Срочность" else "Urgency"
                TagGroup.SPHERE     -> if (isRu) "Сфера" else "Sphere"
                TagGroup.CUSTOM     -> if (isRu) "Пользовательские" else "Custom"
            }
        }

        spinnerGroup.adapter = android.widget.ArrayAdapter(
            this, android.R.layout.simple_spinner_item, groupNames
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spinnerGroup.setSelection(groups.indexOf(TagGroup.CUSTOM))

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.add_custom_tag))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.add)) { _, _ ->
                val name = etName.text?.toString()?.trim()
                if (!name.isNullOrEmpty()) {
                    val color = Color.HSVToColor(floatArrayOf(sliderHue.value, 0.7f, 0.8f))
                    val newTag = Tag(
                        id = UUID.randomUUID().toString(),
                        nameKey = "custom_${UUID.randomUUID()}",
                        nameCustom = name,
                        group = groups[spinnerGroup.selectedItemPosition],
                        color = color,
                        isBuiltIn = false
                    )
                    viewModel.addCustomTag(newTag)
                    refreshCustomTagChips()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun confirmDeleteTag(tagId: String, tagName: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.delete_tag))
            .setMessage(getString(R.string.delete_tag_confirm, tagName))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                viewModel.deleteCustomTag(tagId)
                refreshCustomTagChips()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
