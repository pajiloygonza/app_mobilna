package pl.edu.studenttasks.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import pl.edu.studenttasks.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Optional<Task> findByIdAndDeletedAtIsNull(Long id);
    List<Task> findAllByDeletedAtIsNullOrderByIdAsc();
    List<Task> findAllByStudentIdAndDeletedAtIsNullOrderByIdAsc(Long studentId);

    @Modifying
    @Query("update Task t set t.deletedAt = :time where t.student.id = :id and t.deletedAt is null")
    void softDeleteByStudentId(@Param("id") Long id, @Param("time") Instant time);
}
