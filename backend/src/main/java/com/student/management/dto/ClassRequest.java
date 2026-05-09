package com.student.management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClassRequest {
    @NotBlank(message = "班级名称不能为空")
    private String name;
}
