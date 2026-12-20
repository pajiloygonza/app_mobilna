package com.studenttaskmanager.model.entity

/**
 * Состояние задания. Модель не знает про ресурсы Android:
 * подписи и цвета задаёт слой View (view/task/TaskStatusUi.kt).
 */
enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE,
}
