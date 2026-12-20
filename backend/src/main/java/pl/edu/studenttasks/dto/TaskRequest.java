package pl.edu.studenttasks.dto;

import jakarta.validation.constraints.*;
import pl.edu.studenttasks.entity.TaskStatus;

public record TaskRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 4000) String description,
        @NotNull TaskStatus status,
        @NotNull @Positive Long studentId) {}
