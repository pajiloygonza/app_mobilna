package pl.edu.studenttasks.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tasks")
public class Task extends SoftDeletableEntity {
    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Task() {}

    public Task(String title, String description, TaskStatus status, Student student, Instant createdAt) {
        this.createdAt = createdAt;
        update(title, description, status, student);
    }

    public void update(String title, String description, TaskStatus status, Student student) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.student = student;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskStatus getStatus() { return status; }
    public Student getStudent() { return student; }
    public Instant getCreatedAt() { return createdAt; }
}
