package com.student.management.service;

import com.student.management.dto.StudentRequest;
import com.student.management.dto.StudentUpdateRequest;
import com.student.management.entity.ClassEntity;
import com.student.management.entity.Student;
import com.student.management.exception.BusinessException;
import com.student.management.repository.ClassRepository;
import com.student.management.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRepository classRepository;

    public Page<Student> getAllStudents(int page, int size, String keyword, Long classId) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").descending());

        Specification<Student> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(keyword)) {
                String likePattern = "%" + keyword + "%";
                predicates.add(cb.or(
                        cb.like(root.get("studentNo"), likePattern),
                        cb.like(root.get("name"), likePattern)));
            }

            if (classId != null) {
                predicates.add(cb.equal(root.get("classId"), classId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Student> studentPage = studentRepository.findAll(spec, pageable);

        // 填充班级名称
        studentPage.getContent().forEach(this::fillClassName);
        return studentPage;
    }

    @Transactional
    public Student createStudent(StudentRequest request) {
        // 验证学号唯一性
        if (studentRepository.existsByStudentNo(request.getStudentNo())) {
            logger.warn("创建学生失败: 学号已存在 - {}", request.getStudentNo());
            throw new BusinessException("学号已存在");
        }

        // 验证班级存在
        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new BusinessException("班级不存在"));

        Student student = new Student();
        student.setStudentNo(request.getStudentNo());
        student.setName(request.getName());
        student.setClassId(request.getClassId());

        Student saved = studentRepository.save(student);
        saved.setClassName(classEntity.getName());

        logger.info("创建学生成功: {} - {} (ID: {})", saved.getStudentNo(), saved.getName(), saved.getId());
        return saved;
    }

    @Transactional
    public Student updateStudent(Long id, StudentUpdateRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("学生不存在"));

        // 验证班级存在
        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new BusinessException("班级不存在"));

        student.setName(request.getName());
        student.setClassId(request.getClassId());

        Student saved = studentRepository.save(student);
        saved.setClassName(classEntity.getName());

        logger.info("更新学生成功: {} - {} (ID: {})", saved.getStudentNo(), saved.getName(), saved.getId());
        return saved;
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("学生不存在"));

        studentRepository.deleteById(id);
        logger.info("删除学生成功: {} - {} (ID: {})", student.getStudentNo(), student.getName(), id);
    }

    private void fillClassName(Student student) {
        classRepository.findById(student.getClassId())
                .ifPresent(c -> student.setClassName(c.getName()));
    }
}
