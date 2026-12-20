package pl.edu.studenttasks.entity;

import jakarta.persistence.*;
import java.time.Instant;

@MappedSuperclass
public abstract class SoftDeletableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public Long getId() { return id; }
    public Instant getDeletedAt() { return deletedAt; }

    public void markDeleted(Instant time) {
        this.deletedAt = time;
    }
}
