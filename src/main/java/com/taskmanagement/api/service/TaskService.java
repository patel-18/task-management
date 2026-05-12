package com.taskmanagement.api.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.taskmanagement.api.domain.Task;
import com.taskmanagement.api.exception.TaskNotFoundException;
import com.taskmanagement.api.domain.TaskStatus;
import com.taskmanagement.api.model.CreateTaskRequest;
import com.taskmanagement.api.model.TaskResponse;
import com.taskmanagement.api.model.UpdateTaskRequest;
import com.taskmanagement.api.repository.TaskRepository;

@Service
public class TaskService {

	private final TaskRepository taskRepository;

	public TaskService(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	public List<TaskResponse> listTasks() {
		return taskRepository.findAll().stream().map(TaskResponse::fromEntity).toList();
	}

	public TaskResponse getTask(Long id) {
		return taskRepository.findById(id).map(TaskResponse::fromEntity).orElseThrow(() -> new TaskNotFoundException(id));
	}

	public TaskResponse createTask(CreateTaskRequest request) {
		Instant now = Instant.now();
		Task task = new Task();
		task.setTitle(request.getTitle().trim());
		task.setDescription(request.getDescription());
		task.setDueDate(request.getDueDate());
		task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.pending);
		task.setCreatedAt(now);
		task.setUpdatedAt(now);
		return TaskResponse.fromEntity(taskRepository.save(task));
	}

	public TaskResponse updateTask(Long id, UpdateTaskRequest request) {
		Task task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
		task.setTitle(request.getTitle().trim());
		task.setDescription(request.getDescription());
		task.setDueDate(request.getDueDate());
		task.setStatus(request.getStatus());
		task.touchUpdatedAt();
		return TaskResponse.fromEntity(taskRepository.save(task));
	}

	public void deleteTask(Long id) {
		if (!taskRepository.deleteById(id)) {
			throw new TaskNotFoundException(id);
		}
	}

	public TaskResponse markComplete(Long id) {
		Task task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
		task.setStatus(TaskStatus.completed);
		task.touchUpdatedAt();
		return TaskResponse.fromEntity(taskRepository.save(task));
	}

}
