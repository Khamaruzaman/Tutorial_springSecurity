package com.example.springSecurity.controller;

import com.example.springSecurity.entity.Student;
import com.example.springSecurity.repo.StudentRepo;
import com.example.springSecurity.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class StudentController {
//    List<Student> studentList = new ArrayList<>(List.of(
//            new Student(1,"s1",10),
//            new Student(2,"s2",20),
//            new Student(3,"s3",30)));

    @Autowired
    StudentService studentService;

    @GetMapping("/student")
    public List<Student> getStudentList() {
//        return studentList;
        return studentService.getStudentList();
    }

    @PostMapping("/student")
    public void addStudent(@RequestBody Student student){
        studentService.addStudent(student);
    }

}
