package com.student.management.repository;

import com.student.management.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByStudentNo(String studentNo);

    boolean existsByStudentNo(String studentNo);

    long countByClassId(Long classId);

    List<Student> findByClassId(Long classId);

    @Query("SELECT s FROM Student s WHERE s.studentNo LIKE %:keyword% OR s.name LIKE %:keyword%")
    List<Student> searchByKeyword(@Param("keyword") String keyword);
}
