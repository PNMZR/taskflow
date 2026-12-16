package com.example.taskflow.controller;
import com.example.taskflow.dto.TaskRequest;
import com.example.taskflow.dto.TaskResponse;
import com.example.taskflow.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    public Page<TaskResponse> list(@AuthenticationPrincipal User user,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        return taskService.list(user.getUsername(), page, size);
    }
    @PostMapping
    public TaskResponse create(@AuthenticationPrincipal User user,
                               @Valid @RequestBody TaskRequest req) {
        return taskService.create(user.getUsername(), req);
    }
    @PutMapping("/{id}")
    public TaskResponse update(@AuthenticationPrincipal User user,
                               @PathVariable Long id, @Valid @RequestBody TaskRequest req) {
        return taskService.update(user.getUsername(), id, req);
    }
    @DeleteMapping("/{id}")
    public void delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        taskService.delete(user.getUsername(), id);
    }
}