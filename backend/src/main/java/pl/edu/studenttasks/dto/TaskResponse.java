package pl.edu.studenttasks.dto;

import java.time.Instant;
import pl.edu.studenttasks.entity.TaskStatus;

public record TaskResponse(Long id, String title, String description, TaskStatus status,
                           Long studentId, Instant createdAt, Instant deletedAt) {}
