package com.vedansh.ejlab.controller;

import com.vedansh.ejlab.entity.Course;
import com.vedansh.ejlab.entity.Student;
import com.vedansh.ejlab.exception.StudentNotFoundException;
import com.vedansh.ejlab.repository.CourseRepository;
import com.vedansh.ejlab.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class StudentController {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    StudentController(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello, Spring Boot!";
    }

    @GetMapping("/student")
    public Student getSampleStudent() {
        return new Student("Rahul", "rahul@example.com");
    }

    @GetMapping("/students")
    public List<Student> getStudentList() {
        return studentRepository.findAll();
    }

    @GetMapping("/students/{id}")
    public Student getStudent(@PathVariable int id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @PostMapping("/students")
    public ResponseEntity<Student> addStudent(@Valid @RequestBody Student s) {
        s.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(studentRepository.save(s));
    }

    @PutMapping("/students/{id}")
    public Student updateStudent(@PathVariable int id, @Valid @RequestBody Student studentUpdated) {
        Student s = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        s.setName(studentUpdated.getName());
        s.setEmail(studentUpdated.getEmail());
        return studentRepository.save(s);
    }

    @DeleteMapping("/students/{id}")
    public String deleteStudent(@PathVariable int id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
        return "Student deleted successfully";
    }

    @GetMapping("/students/search/name/{name}")
    public List<Student> searchByName(@PathVariable String name) {
        return studentRepository.findByName(name);
    }

    @GetMapping("/students/search/name/contains/{keyword}")
    public List<Student> searchByNameContaining(@PathVariable String keyword) {
        return studentRepository.findByNameContaining(keyword);
    }

    @GetMapping("/students/search/email/{email}")
    public List<Student> searchByEmail(@PathVariable String email) {
        return studentRepository.findByEmail(email);
    }

    @GetMapping("/students/page")
    public Page<Student> getStudentPage(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    @GetMapping("/students/sort/name")
    public List<Student> getStudentSortedByName() {
        return studentRepository.findAll(Sort.by("name"));
    }

    @GetMapping("/students/sort/email")
    public List<Student> getStudentSortedByEmail() {
        return studentRepository.findAll(Sort.by("email"));
    }

    @GetMapping("/courses")
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }

    @PostMapping("/students/{studentId}/courses")
    public ResponseEntity<Course> addCourseToStudent(@PathVariable int studentId,
                                                     @Valid @RequestBody Course course) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        course.setStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(courseRepository.save(course));
    }
}
