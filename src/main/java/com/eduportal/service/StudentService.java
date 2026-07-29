package com.eduportal.service;

import com.eduportal.dto.StudentRequest;
import com.eduportal.dto.StudentResponse;
import com.eduportal.exception.DuplicateResourceException;
import com.eduportal.exception.ResourceNotFoundException;
import com.eduportal.model.Student;
import com.eduportal.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A student with this email already exists.");
        }
        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new DuplicateResourceException("A student with this roll number already exists.");
        }
        Student student = Student.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .rollNumber(request.getRollNumber())
                .enrollmentDate(request.getEnrollmentDate())
                .department(request.getDepartment())
                .build();
        return toResponse(studentRepository.save(student));
    }

    public StudentResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public List<StudentResponse> getAll() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findOrThrow(id);
        student.setFullName(request.getFullName());
        student.setEnrollmentDate(request.getEnrollmentDate());
        student.setDepartment(request.getDepartment());
        return toResponse(student);
    }

    @Transactional
    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    private Student findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private StudentResponse toResponse(Student s) {
        return StudentResponse.builder()
                .id(s.getId())
                .fullName(s.getFullName())
                .email(s.getEmail())
                .rollNumber(s.getRollNumber())
                .enrollmentDate(s.getEnrollmentDate())
                .department(s.getDepartment())
                .build();
    }
}
