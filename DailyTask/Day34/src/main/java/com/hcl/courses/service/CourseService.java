package com.hcl.courses.service;

import com.hcl.courses.dto.CourseRequest;
import com.hcl.courses.dto.CourseResponse;
import com.hcl.courses.dto.PatchCourseRequest;
import com.hcl.courses.entity.Course;
import com.hcl.courses.exception.CourseNotFoundException;
import com.hcl.courses.exception.DuplicateCourseCodeException;
import com.hcl.courses.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Page<CourseResponse> findAll(Pageable pageable) {
        return courseRepository.findAll(pageable).map(CourseResponse::from);
    }

    public CourseResponse findById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        return CourseResponse.from(course);
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        String code = request.getCourseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCodeIgnoreCase(code)) {
            throw new DuplicateCourseCodeException(code);
        }
        boolean active = request.getActive() == null || request.getActive();
        Course course = new Course(
                code,
                request.getTitle().trim(),
                request.getInstructor().trim(),
                request.getCredits(),
                request.getFee(),
                active);
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));

        String code = request.getCourseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateCourseCodeException(code);
        }

        course.setCourseCode(code);
        course.setTitle(request.getTitle().trim());
        course.setInstructor(request.getInstructor().trim());
        course.setCredits(request.getCredits());
        course.setFee(request.getFee());
        course.setActive(request.getActive() == null || request.getActive());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse patch(Long id, PatchCourseRequest patch) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));

        if (patch.getCourseCode() != null) {
            String code = patch.getCourseCode().trim().toUpperCase();
            if (courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(code, id)) {
                throw new DuplicateCourseCodeException(code);
            }
            course.setCourseCode(code);
        }
        if (patch.getTitle() != null && !patch.getTitle().isBlank()) {
            course.setTitle(patch.getTitle().trim());
        }
        if (patch.getInstructor() != null && !patch.getInstructor().isBlank()) {
            course.setInstructor(patch.getInstructor().trim());
        }
        if (patch.getCredits() != null) {
            course.setCredits(patch.getCredits());
        }
        if (patch.getFee() != null) {
            course.setFee(patch.getFee());
        }
        if (patch.getActive() != null) {
            course.setActive(patch.getActive());
        }
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public void delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new CourseNotFoundException(id);
        }
        courseRepository.deleteById(id);
    }
}
