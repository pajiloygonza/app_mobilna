package com.studenttaskmanager.model.entity

/**
 * Общий признак сущностей, которые хранятся и передаются по API.
 * Нужен обобщённым репозиториям и адаптерам: они работают с любым [Identifiable],
 * не зная, студент это или задание.
 *
 * `id == null` — сущность ещё не сохранена (форма создания).
 */
interface Identifiable {
    val id: Long?
}
