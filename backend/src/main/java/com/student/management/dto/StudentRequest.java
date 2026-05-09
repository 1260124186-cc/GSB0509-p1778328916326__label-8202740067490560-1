package com.student.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StudentRequest {
    @NotBlank(message = "学号不能为空")
    private String studentNo;
    
    @NotBlank(message = "姓名不能为空")
    private String name;
    
    @NotNull(message = "班级不能为空")
    private Long classId;
}
