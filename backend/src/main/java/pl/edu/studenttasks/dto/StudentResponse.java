package pl.edu.studenttasks.dto;

import java.time.Instant;

public record StudentResponse(Long id, String firstName, String lastName, String email, Instant deletedAt) {}
