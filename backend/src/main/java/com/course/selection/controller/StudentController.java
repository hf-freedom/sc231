package com.course.selection.controller;

import com.course.selection.model.SelectionRecord;
import com.course.selection.model.Student;
import com.course.selection.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    @Autowired
    private CourseService courseService;

    @GetMapping
    public List<Student> getAllStudents() {
        return courseService.getAllStudents();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable String id) {
        Student student = courseService.getStudentById(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(student);
    }

    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return courseService.createStudent(student);
    }

    @PostMapping("/{studentId}/select/{courseId}")
    public ResponseEntity<Map<String, Object>> selectCourse(
            @PathVariable String studentId,
            @PathVariable String courseId) {
        Map<String, Object> result = courseService.selectCourse(studentId, courseId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{studentId}/drop/{courseId}")
    public ResponseEntity<Map<String, Object>> dropCourse(
            @PathVariable String studentId,
            @PathVariable String courseId) {
        Map<String, Object> result = courseService.dropCourse(studentId, courseId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{studentId}/remove-waiting/{courseId}")
    public ResponseEntity<Map<String, Object>> removeFromWaitingList(
            @PathVariable String studentId,
            @PathVariable String courseId) {
        Map<String, Object> result = courseService.removeFromWaitingList(studentId, courseId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/records")
    public List<SelectionRecord> getRecords() {
        return courseService.getRecords();
    }
}
