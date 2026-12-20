package com.studenttaskmanager.model.repository.memory

import com.studenttaskmanager.model.entity.SoftDeletable
import com.studenttaskmanager.model.remote.ApiException
import com.studenttaskmanager.model.repository.CrudRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

/**
 * Dane demo w pamięci, zachowujące się jak backend (metoda szablonowa):
 * GET widzi tylko aktywne rekordy, usunięty rekord → 404, trwałe usunięcie
 * działa też na miękko usuniętych. Opóźnienie imituje sieć.
 */
abstract class InMemoryRepository<T : SoftDeletable>(
    private val latencyMs: Long = 400,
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

    protected abstract fun withDeletedAt(item: T, deletedAt: String?): T

    /** Uzupełnia pola nadawane przez serwer przy tworzeniu (np. createdAt). */
    protected open fun onCreate(item: T): T = item

    /** Sprawdzenie ograniczeń jak w bazie (np. unikalny e-mail), wewnątrz blokady. */
    protected open fun checkConstraints(item: T, all: Collection<T>) = Unit

    override suspend fun getAll(): List<T> = io { active() }

    override suspend fun getById(id: Long): T = io { findActive(id) }

    override suspend fun create(item: T): T = io {
        checkConstraints(item, items.values)
        val id = nextId++
        withId(onCreate(item), id).also { items[id] = it }
    }

    override suspend fun update(item: T): T = io {
        val id = requireNotNull(item.id) { "Cannot update a record without id" }
        findActive(id)
        checkConstraints(item, items.values.filter { it.id != id })
        withDeletedAt(item, null).also { items[id] = it }
    }

    override suspend fun softDelete(id: Long) = io {
        items[id] = withDeletedAt(findActive(id), Instant.now().toString())
        onSoftDeleted(id)
    }

    override suspend fun deletePermanently(id: Long) = io {
        if (items.remove(id) == null) throw notFound(id)
        onDeleted(id)
    }

    /** Po miękkim usunięciu, wewnątrz blokady (kaskady). */
    protected open fun onSoftDeleted(id: Long) = Unit

    /** Po trwałym usunięciu, wewnątrz blokady. */
    protected open fun onDeleted(id: Long) = Unit

    /** Zmienia rekordy spełniające warunek (bez opóźnienia — do kaskad z innego repozytorium). */
    internal suspend fun updateWhere(predicate: (T) -> Boolean, change: (T) -> T?) = mutex.withLock {
        items.entries.filter { predicate(it.value) }.forEach { entry ->
            val changed = change(entry.value)
            if (changed == null) items.remove(entry.key) else items[entry.key] = changed
        }
    }

    protected fun active(): List<T> = items.values.filter { !it.isArchived }

    protected fun findActive(id: Long): T = items[id]?.takeIf { !it.isArchived } ?: throw notFound(id)

    private fun notFound(id: Long) = ApiException.NotFound("Record $id not found")

    protected suspend fun <R> io(block: () -> R): R {
        delay(latencyMs)
        return mutex.withLock { block() }
    }

    protected fun now(): String = Instant.now().toString()
}
