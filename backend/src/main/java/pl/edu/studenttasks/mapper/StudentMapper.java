package pl.edu.studenttasks.mapper;

import org.springframework.stereotype.Component;
import pl.edu.studenttasks.dto.*;
import pl.edu.studenttasks.entity.Student;

@Component
public class StudentMapper {
    public Student toEntity(StudentRequest request) {
        return new Student(request.firstName(), request.lastName(), request.email());
    }

    public void update(Student student, StudentRequest request) {
        student.update(request.firstName(), request.lastName(), request.email());
    }

    public StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getFirstName(), student.getLastName(),
                student.getEmail(), student.getDeletedAt());
    }
}
