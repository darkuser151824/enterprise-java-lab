package com.vedansh.ejlab.repository;

import com.vedansh.ejlab.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student,Integer> {
 List<Student> findByName(String name);
 List<Student> findByEmail(String email);
 List<Student> findByNameContaining(String keyword);
}
