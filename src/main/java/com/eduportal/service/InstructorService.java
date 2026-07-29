package com.eduportal.service;

import com.eduportal.dto.InstructorRequest;
import com.eduportal.dto.InstructorResponse;
import com.eduportal.exception.DuplicateResourceException;
import com.eduportal.exception.ResourceNotFoundException;
import com.eduportal.model.Instructor;
import com.eduportal.repository.InstructorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InstructorService {

    private final InstructorRepository instructorRepository;

    @Transactional
    public InstructorResponse create(InstructorRequest request) {
        if (instructorRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An instructor with this email already exists.");
        }
        Instructor instructor = Instructor.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .department(request.getDepartment())
                .build();
        return toResponse(instructorRepository.save(instructor));
    }

    public InstructorResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public List<InstructorResponse> getAll() {
        return instructorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public InstructorResponse update(Long id, InstructorRequest request) {
        Instructor instructor = findOrThrow(id);
        instructor.setFullName(request.getFullName());
        instructor.setDepartment(request.getDepartment());
        return toResponse(instructor);
    }

    @Transactional
    public void delete(Long id) {
        if (!instructorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Instructor not found with id: " + id);
        }
        instructorRepository.deleteById(id);
    }

    private Instructor findOrThrow(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with id: " + id));
    }

    private InstructorResponse toResponse(Instructor i) {
        return InstructorResponse.builder()
                .id(i.getId())
                .fullName(i.getFullName())
                .email(i.getEmail())
                .department(i.getDepartment())
                .build();
    }
}
