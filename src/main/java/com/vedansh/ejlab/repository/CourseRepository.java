package com.vedansh.ejlab.repository;

import com.vedansh.ejlab.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course,Integer> {
}
