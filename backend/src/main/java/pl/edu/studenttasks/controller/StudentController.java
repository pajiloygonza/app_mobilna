package pl.edu.studenttasks.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.studenttasks.dto.*;
import pl.edu.studenttasks.service.CrudService;
import pl.edu.studenttasks.service.StudentService;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {
    private final CrudService<StudentRequest, StudentResponse> service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/students/" + response.id())).body(response);
    }

    @GetMapping
    public List<StudentResponse> list() { return service.list(); }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable("id") @Positive Long id) { return service.get(id); }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable("id") @Positive Long id, @Valid @RequestBody StudentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable("id") @Positive Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> hardDelete(@PathVariable("id") @Positive Long id) {
        service.hardDelete(id);
        return ResponseEntity.noContent().build();
    }
}
