# TagTask — Android To-Do App

Нативное Android-приложение на Kotlin с системой тегов-чипсов, фильтрацией, сортировкой и локализацией RU/EN.

---

## Открытие проекта в Android Studio

### Способ 1 — Прямое открытие (рекомендуется)

1. **File → Open** → выбрать папку `TodoApp`
2. Подождать синхронизации Gradle (1-3 минуты)
3. Если появится ошибка «Gradle sync failed»:
   - **File → Invalidate Caches... → Invalidate and Restart**
   - После перезапуска: **File → Sync Project with Gradle Files**

### Способ 2 — Если синхронизация не проходит

1. **File → New → New Project**
2. Выбрать **Empty Views Activity**, язык **Kotlin**, Min SDK **26**
3. После создания скопировать из архива:
   - `app/src/` → в новый проект
   - `app/build.gradle` → заменить
4. **Sync Now**

### Требования

- **Android Studio:** Giraffe (2022.3.1) или новее
- **JDK:** 11 или 17 (встроенный в Android Studio)
- **Min SDK:** 26 (Android 8.0)
- **Gradle:** 8.0 (скачается автоматически)

---

## Реализованные функции

### ✅ Базовый минимум

- Главный экран со списком задач — `RecyclerView` + `DiffUtil`
- Карточка задачи: название + чекбокс + цветные чипсы
- Экран создания/редактирования задачи
- **4 группы тегов (17 встроенных):**
  - Готовность: Не начата / В процессе / Готова
  - Важность: Низкая / Средняя / Высокая / Критическая
  - Срочность: Не срочно / Срочно / Горит
  - Сфера: Работа / Личное / Дом / Покупки / Здоровье / Финансы / Обучение
- Отметка выполнения — чекбокс + зачёркивание + затемнение
- Удаление — свайп влево/вправо + `Snackbar` с отменой

### 🚀 Роскошный максимум

- **Фильтрация** по любым комбинациям тегов
- **Сортировка:** дата (↑↓), алфавит (↑↓), важность, срочность
- **Room Database** для задач
- **SharedPreferences** для настроек и тегов
- **Пользовательские теги** с выбором группы и цвета (HSV picker)
- **Локализация RU/EN** — переключение в настройках

---

## Архитектура

**Паттерн:** MVVM (Model-View-ViewModel)

```
data/
  Task.kt            — Room Entity
  Tag.kt             — Модель тега + встроенные теги
  TaskDao.kt         — Room DAO (CRUD)
  TodoDatabase.kt    — Room Database
  TaskRepository.kt  — Бизнес-логика задач
  TagRepository.kt   — Хранение тегов (SharedPreferences + Gson)
  AppPreferences.kt  — Настройки (язык, сортировка)

ui/
  MainActivity.kt         — Главный экран (список)
  TaskDetailActivity.kt   — Создание/редактирование
  SettingsActivity.kt     — Настройки
  TaskViewModel.kt        — ViewModel с LiveData
  TaskAdapter.kt          — RecyclerView адаптер
  SwipeToDeleteCallback.kt — Свайп для удаления
```

---

## Технологии

| Библиотека | Версия |
|---|---|
| Kotlin | 1.8.22 |
| Android Gradle Plugin | 8.0.2 |
| Material Design 3 | 1.11.0 |
| Room Database | 2.6.1 |
| Lifecycle (ViewModel, LiveData) | 2.6.2 |
| Kotlin Coroutines | 1.7.3 |
| Gson | 2.10.1 |

---

## Сборка APK

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

---

## Известные проблемы

**Квадратики вместо текста** — эмулятор не поддерживает кириллицу. Решение:
- Использовать реальное устройство
- Или создать AVD с **Google APIs** (не AOSP)

---

## Лицензия

MIT License — свободно используйте и модифицируйте.
