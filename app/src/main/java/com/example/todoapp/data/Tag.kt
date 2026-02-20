package com.example.todoapp.data

enum class TagGroup {
    READINESS,
    IMPORTANCE,
    URGENCY,
    SPHERE,
    CUSTOM
}

data class Tag(
    val id: String,
    val nameKey: String,
    val nameCustom: String = "",
    val group: TagGroup,
    val color: Int,
    val isBuiltIn: Boolean = true
) {
    fun getDisplayName(isRussian: Boolean): String {
        return if (!isBuiltIn && nameCustom.isNotEmpty()) {
            nameCustom
        } else if (isRussian) {
            BUILT_IN_NAMES_RU[nameKey] ?: nameCustom
        } else {
            BUILT_IN_NAMES_EN[nameKey] ?: nameCustom
        }
    }

    companion object {
        val BUILT_IN_NAMES_RU = mapOf(
            "not_started" to "Не начата",
            "in_progress" to "В процессе",
            "done"        to "Готова",
            "low"         to "Низкая",
            "medium"      to "Средняя",
            "high"        to "Высокая",
            "critical"    to "Критическая",
            "not_urgent"  to "Не срочно",
            "urgent"      to "Срочно",
            "on_fire"     to "Горит",
            "work"        to "Работа",
            "personal"    to "Личное",
            "home"        to "Дом",
            "shopping"    to "Покупки",
            "health"      to "Здоровье",
            "finance"     to "Финансы",
            "education"   to "Обучение"
        )

        val BUILT_IN_NAMES_EN = mapOf(
            "not_started" to "Not Started",
            "in_progress" to "In Progress",
            "done"        to "Done",
            "low"         to "Low",
            "medium"      to "Medium",
            "high"        to "High",
            "critical"    to "Critical",
            "not_urgent"  to "Not Urgent",
            "urgent"      to "Urgent",
            "on_fire"     to "On Fire",
            "work"        to "Work",
            "personal"    to "Personal",
            "home"        to "Home",
            "shopping"    to "Shopping",
            "health"      to "Health",
            "finance"     to "Finance",
            "education"   to "Education"
        )

        fun getDefaultTags(): List<Tag> = listOf(
            Tag(id = "not_started", nameKey = "not_started", group = TagGroup.READINESS,  color = 0xFFBDBDBD.toInt()),
            Tag(id = "in_progress", nameKey = "in_progress", group = TagGroup.READINESS,  color = 0xFF42A5F5.toInt()),
            Tag(id = "done",        nameKey = "done",        group = TagGroup.READINESS,  color = 0xFF66BB6A.toInt()),
            Tag(id = "low",         nameKey = "low",         group = TagGroup.IMPORTANCE, color = 0xFF81C784.toInt()),
            Tag(id = "medium",      nameKey = "medium",      group = TagGroup.IMPORTANCE, color = 0xFFFFB74D.toInt()),
            Tag(id = "high",        nameKey = "high",        group = TagGroup.IMPORTANCE, color = 0xFFFF7043.toInt()),
            Tag(id = "critical",    nameKey = "critical",    group = TagGroup.IMPORTANCE, color = 0xFFEF5350.toInt()),
            Tag(id = "not_urgent",  nameKey = "not_urgent",  group = TagGroup.URGENCY,    color = 0xFFA5D6A7.toInt()),
            Tag(id = "urgent",      nameKey = "urgent",      group = TagGroup.URGENCY,    color = 0xFFFFCC02.toInt()),
            Tag(id = "on_fire",     nameKey = "on_fire",     group = TagGroup.URGENCY,    color = 0xFFFF5722.toInt()),
            Tag(id = "work",        nameKey = "work",        group = TagGroup.SPHERE,     color = 0xFF5C6BC0.toInt()),
            Tag(id = "personal",    nameKey = "personal",    group = TagGroup.SPHERE,     color = 0xFFEC407A.toInt()),
            Tag(id = "home",        nameKey = "home",        group = TagGroup.SPHERE,     color = 0xFF8D6E63.toInt()),
            Tag(id = "shopping",    nameKey = "shopping",    group = TagGroup.SPHERE,     color = 0xFF26A69A.toInt()),
            Tag(id = "health",      nameKey = "health",      group = TagGroup.SPHERE,     color = 0xFF66BB6A.toInt()),
            Tag(id = "finance",     nameKey = "finance",     group = TagGroup.SPHERE,     color = 0xFFFFCA28.toInt()),
            Tag(id = "education",   nameKey = "education",   group = TagGroup.SPHERE,     color = 0xFF29B6F6.toInt())
        )

        val GROUP_ORDER = listOf(
            TagGroup.READINESS,
            TagGroup.IMPORTANCE,
            TagGroup.URGENCY,
            TagGroup.SPHERE,
            TagGroup.CUSTOM
        )
    }
}
