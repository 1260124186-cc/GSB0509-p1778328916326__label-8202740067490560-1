package com.student.management.controller;

import com.student.management.dto.ApiResponse;
import com.student.management.dto.ClassRequest;
import com.student.management.dto.ClassResponse;
import com.student.management.entity.ClassEntity;
import com.student.management.service.ClassService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class ClassController {

    @Autowired
    private ClassService classService;

    @GetMapping
    public ApiResponse<List<ClassResponse>> getAllClasses() {
        return ApiResponse.success(classService.getAllClasses());
    }

    @PostMapping
    public ApiResponse<ClassEntity> createClass(@Valid @RequestBody ClassRequest request) {
        ClassEntity created = classService.createClass(request);
        return ApiResponse.success("保存成功", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<ClassEntity> updateClass(
            @PathVariable Long id,
            @Valid @RequestBody ClassRequest request) {
        ClassEntity updated = classService.updateClass(id, request);
        return ApiResponse.success("保存成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteClass(@PathVariable Long id) {
        classService.deleteClass(id);
        return ApiResponse.success("删除成功", null);
    }
}
