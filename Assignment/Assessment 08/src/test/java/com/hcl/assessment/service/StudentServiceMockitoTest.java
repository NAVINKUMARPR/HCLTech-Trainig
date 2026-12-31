package com.hcl.assessment.service;

import com.hcl.assessment.dto.StudentDtos.CreateStudentRequest;
import com.hcl.assessment.dto.StudentDtos.StudentResponse;
import com.hcl.assessment.entity.Student;
import com.hcl.assessment.exception.DuplicateRollNumberException;
import com.hcl.assessment.exception.StudentNotFoundException;
import com.hcl.assessment.repository.StudentRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceMockitoTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(studentRepository, new GradeCalculator());
    }

    @Test
    void registerStudentComputesGradeAndSavesNormalizedRollNumber() {
        CreateStudentRequest request = new CreateStudentRequest(" cs101 ", " Alice ", 75);
        when(studentRepository.existsByRollNumber("CS101")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        StudentResponse response = studentService.registerStudent(request);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).existsByRollNumber("CS101");
        verify(studentRepository).save(captor.capture());
        verifyNoMoreInteractions(studentRepository);

        Student persisted = captor.getValue();
        assertThat(persisted.getRollNumber()).isEqualTo("CS101");
        assertThat(persisted.getName()).isEqualTo("Alice");
        assertThat(persisted.getGrade()).isEqualTo("A");
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.grade()).isEqualTo("A");
    }

    @Test
    void registerStudentThrowsOnDuplicateRollNumberAndNeverSaves() {
        CreateStudentRequest request = new CreateStudentRequest("CS101", "Alice", 80);
        when(studentRepository.existsByRollNumber("CS101")).thenReturn(true);

        assertThatThrownBy(() -> studentService.registerStudent(request))
                .isInstanceOf(DuplicateRollNumberException.class)
                .hasMessageContaining("CS101");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void getStudentByIdReturnsDtoOrThrowsWhenMissing() {
        Student alice = new Student("CS101", "Alice", 60, "B");
        alice.setId(10L);
        when(studentRepository.findById(10L)).thenReturn(Optional.of(alice));
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        StudentResponse found = studentService.getStudentById(10L);
        assertThat(found.name()).isEqualTo("Alice");
        assertThat(found.grade()).isEqualTo("B");

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    void updateMarksRecalculatesGradeAndPersists() {
        Student bob = new Student("CS102", "Bob", 49, "F");
        bob.setId(2L);
        when(studentRepository.findById(2L)).thenReturn(Optional.of(bob));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponse updated = studentService.updateMarks(2L, 50);

        assertThat(updated.marks()).isEqualTo(50);
        assertThat(updated.grade()).isEqualTo("B");
        verify(studentRepository).save(bob);
    }

    @Test
    void listStudentsMapsAllEntities() {
        Student s1 = new Student("CS101", "Alice", 85, "A");
        s1.setId(1L);
        when(studentRepository.findAll()).thenReturn(List.of(s1));

        List<StudentResponse> list = studentService.listStudents();
        assertThat(list).hasSize(1);
        assertThat(list.getFirst().rollNumber()).isEqualTo("CS101");
    }
}
