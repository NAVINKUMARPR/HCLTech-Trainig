package com.hcl.assessment6.student.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hcl.assessment6.student.dto.StudentCreateRequest;
import com.hcl.assessment6.student.dto.StudentPatchRequest;
import com.hcl.assessment6.student.dto.StudentResponse;
import com.hcl.assessment6.student.entity.Student;
import com.hcl.assessment6.student.entity.StudentStatus;
import com.hcl.assessment6.student.exception.DuplicateResourceException;
import com.hcl.assessment6.student.exception.EmptyPatchRequestException;
import com.hcl.assessment6.student.exception.ResourceNotFoundException;
import com.hcl.assessment6.student.mapper.StudentMapper;
import com.hcl.assessment6.student.repository.StudentRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentServiceImpl studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(studentRepository, new StudentMapper());
    }

    @Test
    void createStudentDefaultsStatusToActiveAndNormalizesFields() {
        StudentCreateRequest request = new StudentCreateRequest(
                "cs2026-010",
                "Ananya",
                "Sharma",
                "Ananya.Sharma@University.EDU",
                "Computer Science",
                5,
                8.95,
                LocalDate.of(2004, 8, 14),
                LocalDate.of(2024, 8, 1),
                null);

        when(studentRepository.existsByRollNumberIgnoreCase("cs2026-010")).thenReturn(false);
        when(studentRepository.existsByEmailIgnoreCase("Ananya.Sharma@University.EDU")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        StudentResponse response = studentService.createStudent(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.rollNumber()).isEqualTo("CS2026-010");
        assertThat(response.email()).isEqualTo("ananya.sharma@university.edu");
        assertThat(response.status()).isEqualTo(StudentStatus.ACTIVE);
    }

    @Test
    void createStudentThrowsDuplicateWhenEmailExists() {
        StudentCreateRequest request = new StudentCreateRequest(
                "CS2026-011",
                "Kiran",
                "Rao",
                "kiran.rao@university.edu",
                "Physics",
                3,
                8.1,
                LocalDate.of(2005, 3, 12),
                LocalDate.of(2025, 8, 1),
                StudentStatus.ACTIVE);

        when(studentRepository.existsByRollNumberIgnoreCase("CS2026-011")).thenReturn(false);
        when(studentRepository.existsByEmailIgnoreCase("kiran.rao@university.edu")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("email");
    }

    @Test
    void patchStudentUpdatesOnlyProvidedFields() {
        Student existing = new Student();
        existing.setId(5L);
        existing.setRollNumber("CS2026-005");
        existing.setFirstName("Meera");
        existing.setLastName("Iyer");
        existing.setEmail("meera.iyer@university.edu");
        existing.setDepartment("Computer Science");
        existing.setSemester(4);
        existing.setGpa(8.5);
        existing.setDateOfBirth(LocalDate.of(2005, 2, 10));
        existing.setEnrollmentDate(LocalDate.of(2024, 8, 1));
        existing.setStatus(StudentStatus.ACTIVE);

        when(studentRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentPatchRequest patch = new StudentPatchRequest(
                null, null, null, null, null, 5, 9.05, null, null, null);

        StudentResponse updated = studentService.patchStudent(5L, patch);

        assertThat(updated.semester()).isEqualTo(5);
        assertThat(updated.gpa()).isEqualTo(9.05);
        assertThat(updated.firstName()).isEqualTo("Meera");
        assertThat(updated.department()).isEqualTo("Computer Science");
    }

    @Test
    void patchStudentRejectsEmptyPayload() {
        StudentPatchRequest emptyPatch = new StudentPatchRequest(
                null, null, null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> studentService.patchStudent(1L, emptyPatch))
                .isInstanceOf(EmptyPatchRequestException.class);
    }

    @Test
    void getStudentByIdThrowsNotFoundWhenMissing() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void deleteStudentDeletesExistingRecord() {
        Student existing = new Student();
        existing.setId(7L);
        when(studentRepository.findById(7L)).thenReturn(Optional.of(existing));

        studentService.deleteStudent(7L);

        verify(studentRepository).delete(existing);
    }
}
