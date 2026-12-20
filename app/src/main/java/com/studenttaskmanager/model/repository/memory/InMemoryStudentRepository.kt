package com.studenttaskmanager.model.repository.memory

import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.repository.StudentRepository

class InMemoryStudentRepository : InMemoryRepository<Student>(), StudentRepository {

    override fun seed() = listOf(
        Student(firstName = "Anna", lastName = "Kowalska", email = "anna.kowalska@example.com", group = "INF-21"),
        Student(firstName = "Piotr", lastName = "Nowak", email = "piotr.nowak@example.com", group = "INF-21"),
        Student(firstName = "Olena", lastName = "Shevchenko", email = "olena.shevchenko@example.com", group = "INF-22"),
    )

    override fun withId(item: Student, id: Long) = item.copy(id = id)
}
