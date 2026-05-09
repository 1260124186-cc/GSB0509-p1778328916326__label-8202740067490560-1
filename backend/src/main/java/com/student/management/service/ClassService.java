package com.student.management.service;

import com.student.management.dto.ClassRequest;
import com.student.management.dto.ClassResponse;
import com.student.management.entity.ClassEntity;
import com.student.management.exception.BusinessException;
import com.student.management.repository.ClassRepository;
import com.student.management.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClassService {

    private static final Logger logger = LoggerFactory.getLogger(ClassService.class);

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private StudentRepository studentRepository;

    public List<ClassResponse> getAllClasses() {
        return classRepository.findAll().stream()
                .map(c -> {
                    long studentCount = studentRepository.countByClassId(c.getId());
                    return new ClassResponse(c.getId(), c.getName(), studentCount);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ClassEntity createClass(ClassRequest request) {
        if (classRepository.existsByName(request.getName())) {
            logger.warn("创建班级失败: 班级名称已存在 - {}", request.getName());
            throw new BusinessException("班级名称已存在");
        }

        ClassEntity classEntity = new ClassEntity();
        classEntity.setName(request.getName());
        ClassEntity saved = classRepository.save(classEntity);

        logger.info("创建班级成功: {} (ID: {})", saved.getName(), saved.getId());
        return saved;
    }

    @Transactional
    public ClassEntity updateClass(Long id, ClassRequest request) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new BusinessException("班级不存在"));

        // 检查新名称是否与其他班级重复
        if (!classEntity.getName().equals(request.getName()) &&
                classRepository.existsByName(request.getName())) {
            logger.warn("更新班级失败: 班级名称已存在 - {}", request.getName());
            throw new BusinessException("班级名称已存在");
        }

        classEntity.setName(request.getName());
        ClassEntity saved = classRepository.save(classEntity);

        logger.info("更新班级成功: {} (ID: {})", saved.getName(), saved.getId());
        return saved;
    }

    @Transactional
    public void deleteClass(Long id) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new BusinessException("班级不存在"));

        long studentCount = studentRepository.countByClassId(id);
        if (studentCount > 0) {
            logger.warn("删除班级失败: 班级下有 {} 名学生 - {}", studentCount, classEntity.getName());
            throw new BusinessException("该班级下仍有学生，无法删除。请先将学生转移到其他班级。");
        }

        classRepository.deleteById(id);
        logger.info("删除班级成功: {} (ID: {})", classEntity.getName(), id);
    }
}
