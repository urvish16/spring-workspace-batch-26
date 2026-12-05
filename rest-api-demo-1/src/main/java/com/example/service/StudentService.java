package com.example.service;

import com.example.dtos.StudentRequest;
import com.example.entitites.Student;
import com.example.exceptionHandling.StudentNotFoundException;
import com.example.repositories.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> all(){
        return studentRepository.findAll();
    }

    public Student one(Long id){
        return studentRepository.findById(id).orElseThrow(() ->
                new StudentNotFoundException(id));
    }

    public Student save(Student student){
        return studentRepository.save(student);
    }

    public Student create(StudentRequest request){
        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        return studentRepository.save(student);
    }

    public void delete(Long id){
        studentRepository.deleteById(id);
    }

    public Page<Student> search(String name, Pageable pageable){
        return studentRepository.findByNameContainingIgnoreCase(name, pageable);
    }
}
