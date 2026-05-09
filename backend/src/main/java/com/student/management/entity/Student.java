package com.student.management.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "student_no", unique = true, nullable = false, length = 50)
    private String studentNo;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(name = "class_id", nullable = false)
    private Long classId;
    
    @Transient
    private String className;
}
