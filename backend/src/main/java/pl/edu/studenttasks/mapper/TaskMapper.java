package pl.edu.studenttasks.mapper;

import java.time.Instant;
import org.springframework.stereotype.Component;
import pl.edu.studenttasks.dto.*;
import pl.edu.studenttasks.entity.*;

@Component
public class TaskMapper {
    public Task toEntity(TaskRequest request, Student student, Instant createdAt) {
        return new Task(request.title(), request.description(), request.status(), student, createdAt);
    }

    public void update(Task task, TaskRequest request, Student student) {
        task.update(request.title(), request.description(), request.status(), student);
    }

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.getStatus(),
                task.getStudent().getId(), task.getCreatedAt(), task.getDeletedAt());
    }
}
