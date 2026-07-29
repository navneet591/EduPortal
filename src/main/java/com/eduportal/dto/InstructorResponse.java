package com.eduportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class InstructorResponse {
    private Long id;
    private String fullName;
    private String email;
    private String department;
}
