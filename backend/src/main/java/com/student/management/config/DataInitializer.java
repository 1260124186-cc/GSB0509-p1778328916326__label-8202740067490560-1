package com.student.management.config;

import com.student.management.entity.Admin;
import com.student.management.entity.ClassEntity;
import com.student.management.entity.Student;
import com.student.management.repository.AdminRepository;
import com.student.management.repository.ClassRepository;
import com.student.management.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initData(
            AdminRepository adminRepository,
            ClassRepository classRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // 初始化管理员
            if (adminRepository.count() == 0) {
                Admin admin = new Admin();
                admin.setUsername("admin");
                admin.setPasswordHash(passwordEncoder.encode("123456"));
                adminRepository.save(admin);
                logger.info("默认管理员账号已创建: admin/123456");
            }

            // 初始化班级
            if (classRepository.count() == 0) {
                List<ClassEntity> classes = new ArrayList<>();
                String[] classNames = {
                        "一年级1班", "一年级2班", "一年级3班",
                        "二年级1班", "二年级2班"
                };

                for (String name : classNames) {
                    ClassEntity classEntity = new ClassEntity();
                    classEntity.setName(name);
                    classes.add(classEntity);
                }

                classRepository.saveAll(classes);
                logger.info("初始化 {} 个班级", classes.size());
            }

            // 初始化学生
            if (studentRepository.count() == 0) {
                List<ClassEntity> allClasses = classRepository.findAll();
                List<Student> students = new ArrayList<>();

                String[] lastNames = { "张", "李", "王", "刘", "陈", "杨", "黄", "赵", "周", "吴" };
                String[] firstNames = { "伟", "芳", "娜", "秀英", "敏", "静", "丽", "强", "磊", "军", "洋", "勇" };

                int studentNo = 2024001;
                for (ClassEntity classEntity : allClasses) {
                    // 每个班级 8 名学生
                    for (int i = 0; i < 8; i++) {
                        Student student = new Student();
                        student.setStudentNo(String.valueOf(studentNo++));
                        student.setName(lastNames[i % lastNames.length] + firstNames[i % firstNames.length]);
                        student.setClassId(classEntity.getId());
                        students.add(student);
                    }
                }

                studentRepository.saveAll(students);
                logger.info("初始化 {} 名学生", students.size());
            }

            logger.info("数据初始化完成");
        };
    }
}
