package com.eduportal.service;

import com.eduportal.dto.EnrollmentRequest;
import com.eduportal.dto.EnrollmentResponse;
import com.eduportal.exception.InvalidRequestException;
import com.eduportal.exception.ResourceNotFoundException;
import com.eduportal.model.Course;
import com.eduportal.model.Enrollment;
import com.eduportal.model.Grade;
import com.eduportal.model.Student;
import com.eduportal.repository.CourseRepository;
import com.eduportal.repository.EnrollmentRepository;
import com.eduportal.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public EnrollmentResponse enroll(EnrollmentRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + request.getCourseId()));

        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new InvalidRequestException("This student is already enrolled in this course.");
        }

        long currentEnrolled = enrollmentRepository.countByCourseId(course.getId());
        if (currentEnrolled >= course.getCapacity()) {
            throw new InvalidRequestException("This course has reached its enrollment capacity.");
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .grade(Grade.IN_PROGRESS)
                .build();

        return toResponse(enrollmentRepository.save(enrollment));
    }

    public List<EnrollmentResponse> getByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream().map(this::toResponse).toList();
    }

    public List<EnrollmentResponse> getByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public EnrollmentResponse assignGrade(Long enrollmentId, Grade grade) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
        enrollment.setGrade(grade);
        return toResponse(enrollment);
    }

    @Transactional
    public void unenroll(Long enrollmentId) {
        if (!enrollmentRepository.existsById(enrollmentId)) {
            throw new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId);
        }
        enrollmentRepository.deleteById(enrollmentId);
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        return EnrollmentResponse.builder()
                .id(e.getId())
                .studentId(e.getStudent().getId())
                .studentName(e.getStudent().getFullName())
                .courseId(e.getCourse().getId())
                .courseTitle(e.getCourse().getTitle())
                .enrolledOn(e.getEnrolledOn())
                .grade(e.getGrade())
                .build();
    }
}
