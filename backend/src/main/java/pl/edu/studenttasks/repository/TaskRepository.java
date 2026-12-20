package pl.edu.studenttasks.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import pl.edu.studenttasks.entity.Task;
import pl.edu.studenttasks.entity.TaskStatus;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Optional<Task> findByIdAndDeletedAtIsNull(Long id);
    List<Task> findAllByDeletedAtIsNullOrderByIdAsc();
    List<Task> findAllByStudentIdAndDeletedAtIsNullOrderByIdAsc(Long studentId);
    List<Task> findAllByStatusAndDeletedAtIsNullOrderByIdAsc(TaskStatus status);
    List<Task> findAllByStudentIdAndStatusAndDeletedAtIsNullOrderByIdAsc(Long studentId, TaskStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Task t where t.id = :id and t.deletedAt is null")
    Optional<Task> findActiveForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Task t where t.id = :id")
    Optional<Task> findForUpdate(@Param("id") Long id);

    @Modifying(flushAutomatically = true)
    @Query("update Task t set t.deletedAt = :time where t.student.id = :id and t.deletedAt is null")
    void softDeleteByStudentId(@Param("id") Long id, @Param("time") Instant time);
}
