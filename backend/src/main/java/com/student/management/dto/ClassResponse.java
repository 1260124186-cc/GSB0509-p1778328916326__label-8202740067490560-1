package com.student.management.dto;

import lombok.Data;

@Data
public class ClassResponse {
    private Long id;
    private String name;
    private Long studentCount;
    
    public ClassResponse(Long id, String name, Long studentCount) {
        this.id = id;
        this.name = name;
        this.studentCount = studentCount;
    }
}
