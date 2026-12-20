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
        Student student = findStudentForUpdate(request.studentId());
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
        return listFiltered(null, null);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listFiltered(Long studentId, TaskStatus status) {
        if (studentId != null) {
            findStudent(studentId);
        }
        List<Task> result;
        if (studentId != null && status != null) {
            result = tasks.findAllByStudentIdAndStatusAndDeletedAtIsNullOrderByIdAsc(studentId, status);
        } else if (studentId != null) {
            result = tasks.findAllByStudentIdAndDeletedAtIsNullOrderByIdAsc(studentId);
        } else if (status != null) {
            result = tasks.findAllByStatusAndDeletedAtIsNullOrderByIdAsc(status);
        } else {
            result = tasks.findAllByDeletedAtIsNullOrderByIdAsc();
        }
        return result.stream().map(mapper::toResponse).toList();
    }

    @Override
    public TaskResponse update(Long id, TaskRequest request) {
        Student student = findStudentForUpdate(request.studentId());
        Task task = findActiveForUpdate(id);
        mapper.update(task, request, student);
        return mapper.toResponse(task);
    }

    @Override
    public void softDelete(Long id) {
        findActiveForUpdate(id).markDeleted(clock.instant());
    }

    @Override
    public void hardDelete(Long id) {
        Task task = tasks.findForUpdate(id)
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

    private Task findActiveForUpdate(Long id) {
        return tasks.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private Student findStudentForUpdate(Long id) {
        return students.findActiveForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }
}
