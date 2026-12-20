package com.studenttaskmanager.model.repository.memory

import com.studenttaskmanager.model.entity.Identifiable
import com.studenttaskmanager.model.repository.CrudRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Общая реализация CRUD в памяти. Наследник задаёт только начальные данные
 * и способ присвоить id ([withId]) — шаблонный метод.
 *
 * Задержка имитирует сеть, чтобы на экранах было видно состояние загрузки.
 */
abstract class InMemoryRepository<T : Identifiable>(
    private val latencyMs: Long = 500,
) : CrudRepository<T> {

    private val mutex = Mutex()
    private var nextId = 1L
    private val items: MutableMap<Long, T> by lazy {
        linkedMapOf<Long, T>().also { map ->
            seed().forEach { item ->
                val id = nextId++
                map[id] = withId(item, id)
            }
        }
    }

    protected abstract fun seed(): List<T>

    protected abstract fun withId(item: T, id: Long): T

    override suspend fun getAll(): List<T> = io { items.values.toList() }

    override suspend fun getById(id: Long): T = io {
        items[id] ?: throw NoSuchElementException("Record #$id not found")
    }

    override suspend fun create(item: T): T = io {
        val id = nextId++
        withId(item, id).also { items[id] = it }
    }

    override suspend fun update(item: T): T = io {
        val id = requireNotNull(item.id) { "Cannot update a record without id" }
        if (id !in items) throw NoSuchElementException("Record #$id not found")
        item.also { items[id] = it }
    }

    override suspend fun delete(id: Long) {
        io { items.remove(id) ?: throw NoSuchElementException("Record #$id not found") }
    }

    protected suspend fun <R> io(block: () -> R): R {
        delay(latencyMs)
        return mutex.withLock { block() }
    }
}
