package pl.edu.studenttasks.service;

import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.studenttasks.dto.*;
import pl.edu.studenttasks.entity.*;
import pl.edu.studenttasks.exception.ResourceNotFoundException;
import pl.edu.studenttasks.mapper.TaskMapper;
import pl.edu.studenttasks.repository.StudentRepository;
import pl.edu.studenttasks.repository.TaskRepository;

@Service
@Transactional
public class TaskService implements CrudService<TaskRequest, TaskResponse> {
    private final TaskRepository tasks;
    private final StudentRepository students;
    private final TaskMapper mapper;
    private final Clock clock;

    public TaskService(TaskRepository tasks, StudentRepository students, TaskMapper mapper, Clock clock) {
        this.tasks = tasks;
        this.students = students;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public TaskResponse create(TaskRequest request) {
        Student student = findStudent(request.studentId());
        return mapper.toResponse(tasks.save(mapper.toEntity(request, student, clock.instant())));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse get(Long id) {
        return mapper.toResponse(findActive(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> list() {
        return tasks.findAllByDeletedAtIsNullOrderByIdAsc().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listForStudent(Long studentId) {
        findStudent(studentId);
        return tasks.findAllByStudentIdAndDeletedAtIsNullOrderByIdAsc(studentId)
                .stream().map(mapper::toResponse).toList();
    }

    @Override
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = findActive(id);
        mapper.update(task, request, findStudent(request.studentId()));
        return mapper.toResponse(task);
    }

    @Override
    public void softDelete(Long id) {
        findActive(id).markDeleted(clock.instant());
    }

    @Override
    public void hardDelete(Long id) {
        Task task = tasks.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        tasks.delete(task);
    }

    private Task findActive(Long id) {
        return tasks.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private Student findStudent(Long id) {
        return students.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }
}
