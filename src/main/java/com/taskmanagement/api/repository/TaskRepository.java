package com.taskmanagement.api.repository;

import java.util.List;
import java.util.Optional;

import com.taskmanagement.api.domain.Task;

public interface TaskRepository {

	List<Task> findAll();

	Optional<Task> findById(Long id);

	Task save(Task task);

	boolean deleteById(Long id);
}
