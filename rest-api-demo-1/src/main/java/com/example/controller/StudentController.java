package com.example.controller;

import com.example.dtos.EnrollmentResponse;
import com.example.dtos.StudentRequest;
import com.example.dtos.StudentResponse;
import com.example.entitites.Student;
import com.example.service.EnrollmentService;
import com.example.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;

    public StudentController(StudentService studentService, EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/{id}")
    public Student getSingleStudent(@PathVariable Long id){
        return studentService.one(id);
    }

    @PostMapping
    public ResponseEntity<StudentResponse>  create(@Valid @RequestBody StudentRequest request){
        Student saved = studentService.create(request);

        StudentResponse body = new StudentResponse(saved.getId(),
                saved.getName(), saved.getEmail());

        URI location =  URI.create("/api/students/"+ saved.getId());

        return ResponseEntity.created(location).body(body);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> update(@PathVariable Long id
            , @Valid @RequestBody StudentRequest request){
        Student old = studentService.one(id);
        old.setName(request.getName());
        old.setEmail(request.getEmail());

        Student saved = studentService.save(old);

        return ResponseEntity.ok(new StudentResponse(saved.getId(),
                saved.getName(), saved.getEmail()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id){
        studentService.delete(id);
    }

    @GetMapping
    public Page<Student> search(@RequestParam(defaultValue = "") String name,
                                @PageableDefault(size = 5, sort = "name")Pageable pageable){
        return studentService.search(name, pageable);
    }

    @GetMapping("/{id}/enrollments")
    public List<EnrollmentResponse> enrollmentsForStudent(@PathVariable Long id){
        return enrollmentService.byStudent(id);
    }

}
