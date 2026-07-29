package com.eduportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class CourseResponse {
    private Long id;
    private String code;
    private String title;
    private Integer credits;
    private Integer capacity;
    private Long instructorId;
    private String instructorName;
    private long enrolledCount;
}
