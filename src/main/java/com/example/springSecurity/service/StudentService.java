package com.example.springSecurity.service;

import com.example.springSecurity.entity.Student;
import com.example.springSecurity.repo.StudentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    @Autowired
    StudentRepo studentRepo;
    public List<Student> getStudentList()
    {
        return studentRepo.findAll();
    }

    public void addStudent(Student student)
    {
        studentRepo.save(student);
    }
}
