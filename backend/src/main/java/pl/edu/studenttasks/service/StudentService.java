package pl.edu.studenttasks.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.studenttasks.dto.*;
import pl.edu.studenttasks.entity.Student;
import pl.edu.studenttasks.exception.ResourceNotFoundException;
import pl.edu.studenttasks.mapper.StudentMapper;
import pl.edu.studenttasks.repository.StudentRepository;
import pl.edu.studenttasks.repository.TaskRepository;

@Service
@Transactional
public class StudentService implements CrudService<StudentRequest, StudentResponse> {
    private final StudentRepository students;
    private final TaskRepository tasks;
    private final StudentMapper mapper;
    private final Clock clock;

    public StudentService(StudentRepository students, TaskRepository tasks, StudentMapper mapper, Clock clock) {
        this.students = students;
        this.tasks = tasks;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public StudentResponse create(StudentRequest request) {
        return mapper.toResponse(students.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse get(Long id) {
        return mapper.toResponse(findActive(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> list() {
        return students.findAllByDeletedAtIsNullOrderByIdAsc().stream().map(mapper::toResponse).toList();
    }

    @Override
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findActiveForUpdate(id);
        mapper.update(student, request);
        return mapper.toResponse(student);
    }

    @Override
    public void softDelete(Long id) {
        Student student = findActiveForUpdate(id);
        Instant time = clock.instant();
        student.markDeleted(time);
        tasks.softDeleteByStudentId(id, time);
    }

    @Override
    public void hardDelete(Long id) {
        Student student = students.findForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        students.delete(student);
    }

    private Student findActive(Long id) {
        return students.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    private Student findActiveForUpdate(Long id) {
        return students.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }
}
