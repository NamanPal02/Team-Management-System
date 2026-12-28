package com.teamflow.controller;

import com.teamflow.dto.TaskRequest;
import com.teamflow.dto.TaskResponse;
import com.teamflow.enums.TaskStatus;
import com.teamflow.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(taskService.createTask(request));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {

        return ResponseEntity.ok(
                taskService.getAllTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                taskService.getTaskResponseById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable("id") Long id,
            @Valid @RequestBody TaskRequest request) {

        return ResponseEntity.ok(
                taskService.updateTask(id, request));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable("id") Long id,
            @RequestParam("userId") Long userId) {

        return ResponseEntity.ok(
                taskService.assignTask(id, userId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") TaskStatus status) {

        return ResponseEntity.ok(
                taskService.updateTaskStatus(id, status));
    }
    @PatchMapping("/{id}/unassign")
    public ResponseEntity<TaskResponse> unassignTask(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                taskService.unassignTask(id));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("id") Long id) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }
}