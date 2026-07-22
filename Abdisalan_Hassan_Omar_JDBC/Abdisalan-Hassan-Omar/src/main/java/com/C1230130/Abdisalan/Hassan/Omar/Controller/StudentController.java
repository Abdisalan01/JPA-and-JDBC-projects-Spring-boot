package com.C1230130.Abdisalan.Hassan.Omar.Controller;

import com.C1230130.Abdisalan.Hassan.Omar.Services.StudentService;
import com.C1230130.Abdisalan.Hassan.Omar.dto.StudentRequest;
import com.C1230130.Abdisalan.Hassan.Omar.dto.StudentResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@AllArgsConstructor
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        return ResponseEntity.ok(
                studentService.findAllStudents()
        );
    }

    @GetMapping("/{id}")


    public ResponseEntity<StudentResponse> getStudent(
            @PathVariable
            @Positive(message = "Id must be greater than zero")
            int id
    ) {
        return ResponseEntity.ok(
                studentService.findStudentById(id)
        );
    }

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(
            @Valid @RequestBody StudentRequest request
    ) {
        StudentResponse response =
                studentService.createStudent(request);




        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")


    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable
            @Positive(message = "Id must be greater than zero")
            int id,

            @Valid @RequestBody StudentRequest request
    ) {
        return ResponseEntity.ok(
                studentService.modifyStudent(id, request)
        );
    }

    @DeleteMapping("/{id}")






    public ResponseEntity<String> deleteStudent(
            @PathVariable

            @Positive(message = "Id must be greater than zero")


            int id
    ) {
        return ResponseEntity.ok(
                studentService.removeStudent(id)
        );
    }
}
