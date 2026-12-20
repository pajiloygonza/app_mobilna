package com.studenttaskmanager.model.repository.memory

import com.studenttaskmanager.model.entity.SoftDeletable
import com.studenttaskmanager.model.repository.CrudRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

/**
 * Wspólna implementacja CRUD w pamięci (metoda szablonowa): podklasa podaje
 * dane startowe i sposób kopiowania encji z nowym id / deletedAt.
 * Opóźnienie imituje sieć, żeby było widać stan ładowania.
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

    override suspend fun getAll(archived: Boolean): List<T> =
        io { items.values.filter { it.isArchived == archived } }

    override suspend fun getById(id: Long): T = io { find(id) }

    override suspend fun create(item: T): T = io {
        val id = nextId++
        withId(onCreate(item), id).also { items[id] = it }
    }

    override suspend fun update(item: T): T = io {
        val id = requireNotNull(item.id) { "Cannot update a record without id" }
        val current = find(id)
        withDeletedAt(item, current.deletedAt).also { items[id] = it }
    }

    override suspend fun archive(id: Long) = io {
        items[id] = withDeletedAt(find(id), Instant.now().toString())
    }

    override suspend fun restore(id: Long) = io {
        items[id] = withDeletedAt(find(id), null)
    }

    override suspend fun deletePermanently(id: Long) = io {
        find(id)
        items.remove(id)
        onDeleted(id)
    }

    /** Wywoływane po trwałym usunięciu, wewnątrz blokady. */
    protected open fun onDeleted(id: Long) = Unit

    /** Usuwa rekordy spełniające warunek (bez opóźnienia — do kaskad). */
    internal suspend fun removeWhere(predicate: (T) -> Boolean) {
        mutex.withLock { items.values.removeAll(predicate) }
    }

    private fun find(id: Long): T =
        items[id] ?: throw NoSuchElementException("Record #$id not found")

    protected suspend fun <R> io(block: () -> R): R {
        delay(latencyMs)
        return mutex.withLock { block() }
    }
}
