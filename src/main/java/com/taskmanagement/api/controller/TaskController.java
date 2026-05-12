package com.taskmanagement.api.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.api.model.CreateTaskRequest;
import com.taskmanagement.api.model.TaskResponse;
import com.taskmanagement.api.model.UpdateTaskRequest;
import com.taskmanagement.api.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/tasks")
@Validated
public class TaskController {

	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@GetMapping
	public List<TaskResponse> listTasks() {
		return taskService.listTasks();
	}

	@GetMapping("/{id}")
	public TaskResponse getTask(@PathVariable Long id) {
		return taskService.getTask(id);
	}

	@PostMapping
	public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
		TaskResponse created = taskService.createTask(request);
		URI location = URI.create("/tasks/" + created.getId());
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
		return taskService.updateTask(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
		taskService.deleteTask(id);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/{id}/complete")
	public ResponseEntity<TaskResponse> completeTask(@PathVariable Long id) {
		return ResponseEntity.ok(taskService.markComplete(id));
	}
}
