package pl.edu.studenttasks.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.studenttasks.dto.*;
import pl.edu.studenttasks.entity.TaskStatus;
import pl.edu.studenttasks.service.TaskService;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        TaskResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/tasks/" + response.id())).body(response);
    }

    @GetMapping
    public List<TaskResponse> list(
            @RequestParam(name = "studentId", required = false) @Positive Long studentId,
            @RequestParam(name = "status", required = false) TaskStatus status) {
        return service.listFiltered(studentId, status);
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable("id") @Positive Long id) { return service.get(id); }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable("id") @Positive Long id, @Valid @RequestBody TaskRequest request) {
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
