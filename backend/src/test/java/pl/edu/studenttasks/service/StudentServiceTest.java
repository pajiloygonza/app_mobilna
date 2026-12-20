package pl.edu.studenttasks.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.studenttasks.dto.StudentRequest;
import pl.edu.studenttasks.dto.StudentResponse;
import pl.edu.studenttasks.entity.Student;
import pl.edu.studenttasks.exception.ResourceNotFoundException;
import pl.edu.studenttasks.mapper.StudentMapper;
import pl.edu.studenttasks.repository.StudentRepository;
import pl.edu.studenttasks.repository.TaskRepository;

import java.util.Optional;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository students;
    @Mock TaskRepository tasks;
    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService(students, tasks, new StudentMapper(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void createsStudent() {
        var request = new StudentRequest("Anna", "Nowak", "anna@example.com");
        when(students.save(any(Student.class))).thenAnswer(call -> call.getArgument(0));
        StudentResponse response = service.create(request);
        assertEquals("anna@example.com", response.email());
        verify(students).save(any(Student.class));
    }

    @Test
    void missingStudentIsReported() {
        when(students.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(42L));
    }

    @Test
    void softDeleteAlsoMarksTasks() {
        var student = new Student("Anna", "Nowak", "anna@example.com");
        when(students.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.of(student));
        service.softDelete(42L);
        assertNotNull(student.getDeletedAt());
        verify(tasks).softDeleteByStudentId(42L, student.getDeletedAt());
    }

    @Test
    void hardDeleteAcceptsAlreadySoftDeletedStudent() {
        var student = new Student("Anna", "Nowak", "anna@example.com");
        when(students.findById(42L)).thenReturn(Optional.of(student));
        service.hardDelete(42L);
        verify(students).delete(student);
    }
}
