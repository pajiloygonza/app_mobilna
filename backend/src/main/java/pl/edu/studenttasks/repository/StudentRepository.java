package pl.edu.studenttasks.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.studenttasks.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByIdAndDeletedAtIsNull(Long id);
    List<Student> findAllByDeletedAtIsNullOrderByIdAsc();
}
