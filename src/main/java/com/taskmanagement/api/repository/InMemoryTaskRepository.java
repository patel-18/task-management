package com.taskmanagement.api.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.taskmanagement.api.domain.Task;

@Repository
public class InMemoryTaskRepository implements TaskRepository {

	private final Map<Long, Task> store = new ConcurrentHashMap<>();
	private final AtomicLong idSequence = new AtomicLong(1);

	@Override
	public List<Task> findAll() {
		List<Task> list = new ArrayList<>(store.values());
		list.sort(Comparator.comparing(Task::getId));
		return list;
	}

	@Override
	public Optional<Task> findById(Long id) {
		return Optional.ofNullable(store.get(id));
	}

	@Override
	public Task save(Task task) {
		if (task.getId() == null) {
			task.setId(idSequence.getAndIncrement());
		}
		store.put(task.getId(), task);
		return task;
	}

	@Override
	public boolean deleteById(Long id) {
		return store.remove(id) != null;
	}
}
