package pl.edu.studenttasks.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.studenttasks.dto.TaskRequest;
import pl.edu.studenttasks.entity.Student;
import pl.edu.studenttasks.entity.Task;
import pl.edu.studenttasks.entity.TaskStatus;
import pl.edu.studenttasks.exception.ResourceNotFoundException;
import pl.edu.studenttasks.mapper.TaskMapper;
import pl.edu.studenttasks.repository.StudentRepository;
import pl.edu.studenttasks.repository.TaskRepository;

import java.util.Optional;
import java.util.List;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock TaskRepository tasks;
    @Mock StudentRepository students;
    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(tasks, students, new TaskMapper(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void createsTaskForActiveStudent() {
        var student = new Student("Anna", "Nowak", "anna@example.com");
        when(students.findActiveForUpdate(1L)).thenReturn(Optional.of(student));
        when(tasks.save(any(Task.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.create(new TaskRequest("Read", "Chapter 1", TaskStatus.TODO, 1L));
        assertEquals("Read", result.title());
        assertNotNull(result.createdAt());
    }

    @Test
    void rejectsMissingStudent() {
        when(students.findActiveForUpdate(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(new TaskRequest("Read", "Chapter 1", TaskStatus.TODO, 1L)));
        verify(tasks, never()).save(any());
    }

    @Test
    void softDeleteMarksTask() {
        var task = new Task("Read", "Chapter 1", TaskStatus.TODO,
                new Student("Anna", "Nowak", "anna@example.com"), Instant.parse("2026-01-01T00:00:00Z"));
        when(tasks.findActiveForUpdate(2L)).thenReturn(Optional.of(task));
        service.softDelete(2L);
        assertNotNull(task.getDeletedAt());
    }

    @Test
    void filtersByStudentAndStatus() {
        when(students.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.of(new Student("Anna", "Nowak", "anna@example.com")));
        when(tasks.findAllByStudentIdAndStatusAndDeletedAtIsNullOrderByIdAsc(1L, TaskStatus.DONE))
                .thenReturn(List.of());
        assertTrue(service.listFiltered(1L, TaskStatus.DONE).isEmpty());
        verify(tasks).findAllByStudentIdAndStatusAndDeletedAtIsNullOrderByIdAsc(1L, TaskStatus.DONE);
    }

    @Test
    void filtersByStatusWithoutStudent() {
        when(tasks.findAllByStatusAndDeletedAtIsNullOrderByIdAsc(TaskStatus.TODO)).thenReturn(List.of());
        assertTrue(service.listFiltered(null, TaskStatus.TODO).isEmpty());
        verify(tasks).findAllByStatusAndDeletedAtIsNullOrderByIdAsc(TaskStatus.TODO);
    }

    @Test
    void hardDeleteAcceptsSoftDeletedTask() {
        var task = new Task("Read", "Chapter 1", TaskStatus.TODO,
                new Student("Anna", "Nowak", "anna@example.com"), Instant.parse("2026-01-01T00:00:00Z"));
        task.markDeleted(Instant.parse("2026-01-02T00:00:00Z"));
        when(tasks.findForUpdate(2L)).thenReturn(Optional.of(task));
        service.hardDelete(2L);
        verify(tasks).delete(task);
    }
}
