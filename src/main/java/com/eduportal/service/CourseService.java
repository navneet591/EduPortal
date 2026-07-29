package com.eduportal.service;

import com.eduportal.dto.CourseRequest;
import com.eduportal.dto.CourseResponse;
import com.eduportal.exception.DuplicateResourceException;
import com.eduportal.exception.ResourceNotFoundException;
import com.eduportal.model.Course;
import com.eduportal.model.Instructor;
import com.eduportal.repository.CourseRepository;
import com.eduportal.repository.EnrollmentRepository;
import com.eduportal.repository.InstructorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public CourseResponse create(CourseRequest request) {
        if (courseRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("A course with this code already exists.");
        }
        Instructor instructor = null;
        if (request.getInstructorId() != null) {
            instructor = instructorRepository.findById(request.getInstructorId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Instructor not found with id: " + request.getInstructorId()));
        }
        Course course = Course.builder()
                .code(request.getCode())
                .title(request.getTitle())
                .credits(request.getCredits())
                .capacity(request.getCapacity() != null ? request.getCapacity() : 30)
                .instructor(instructor)
                .build();
        return toResponse(courseRepository.save(course));
    }

    public CourseResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public List<CourseResponse> getAll() {
        return courseRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findOrThrow(id);
        course.setTitle(request.getTitle());
        course.setCredits(request.getCredits());
        if (request.getCapacity() != null) course.setCapacity(request.getCapacity());
        if (request.getInstructorId() != null) {
            Instructor instructor = instructorRepository.findById(request.getInstructorId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Instructor not found with id: " + request.getInstructorId()));
            course.setInstructor(instructor);
        }
        return toResponse(course);
    }

    @Transactional
    public void delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    private Course findOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    private CourseResponse toResponse(Course c) {
        return CourseResponse.builder()
                .id(c.getId())
                .code(c.getCode())
                .title(c.getTitle())
                .credits(c.getCredits())
                .capacity(c.getCapacity())
                .instructorId(c.getInstructor() != null ? c.getInstructor().getId() : null)
                .instructorName(c.getInstructor() != null ? c.getInstructor().getFullName() : null)
                .enrolledCount(enrollmentRepository.countByCourseId(c.getId()))
                .build();
    }
}
