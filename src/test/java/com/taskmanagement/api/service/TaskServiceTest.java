package com.taskmanagement.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.taskmanagement.api.domain.Task;
import com.taskmanagement.api.domain.TaskStatus;
import com.taskmanagement.api.exception.TaskNotFoundException;
import com.taskmanagement.api.model.TaskResponse;
import com.taskmanagement.api.repository.TaskRepository;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

	@Mock
	private TaskRepository taskRepository;

	@InjectMocks
	private TaskService taskService;

	@Test
	void markComplete_setsStatusCompleted_andPersists() {
		Instant created = Instant.parse("2026-01-01T10:00:00Z");
		Task existing = new Task();
		existing.setId(1L);
		existing.setTitle("Ship API");
		existing.setDescription("");
		existing.setDueDate(null);
		existing.setStatus(TaskStatus.in_progress);
		existing.setCreatedAt(created);
		existing.setUpdatedAt(created);

		when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

		TaskResponse result = taskService.markComplete(1L);

		assertThat(result.getStatus()).isEqualTo(TaskStatus.completed);
		verify(taskRepository).save(argThat(t -> t.getStatus() == TaskStatus.completed && t.getId() == 1L));
	}

	@Test
	void markComplete_unknownId_throws() {
		when(taskRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> taskService.markComplete(99L)).isInstanceOf(TaskNotFoundException.class)
				.hasMessageContaining("99");
	}
}
