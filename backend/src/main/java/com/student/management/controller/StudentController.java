package com.student.management.controller;

import com.student.management.dto.ApiResponse;
import com.student.management.dto.StudentRequest;
import com.student.management.dto.StudentUpdateRequest;
import com.student.management.entity.Student;
import com.student.management.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public ApiResponse<Page<Student>> getAllStudents(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long classId) {
        return ApiResponse.success(studentService.getAllStudents(page, size, keyword, classId));
    }

    @PostMapping
    public ApiResponse<Student> createStudent(@Valid @RequestBody StudentRequest request) {
        Student created = studentService.createStudent(request);
        return ApiResponse.success("保存成功", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Student> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentUpdateRequest request) {
        Student updated = studentService.updateStudent(id, request);
        return ApiResponse.success("保存成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ApiResponse.success("删除成功", null);
    }
}
