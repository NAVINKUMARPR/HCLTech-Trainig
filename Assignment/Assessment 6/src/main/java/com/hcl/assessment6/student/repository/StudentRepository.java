package com.hcl.assessment6.student.repository;

import com.hcl.assessment6.student.entity.Student;
import com.hcl.assessment6.student.entity.StudentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByRollNumberIgnoreCaseAndIdNot(String rollNumber, Long id);

    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);

    List<Student> findByDepartmentIgnoreCase(String department);

    List<Student> findByStatus(StudentStatus status);

    List<Student> findByDepartmentIgnoreCaseAndStatus(String department, StudentStatus status);
}
