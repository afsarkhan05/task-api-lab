package com.example.task.service;

import com.example.task.dto.CreateTaskRequest;
import com.example.task.dto.TaskResponse;
import com.example.task.dto.UpdateTaskRequest;
import com.example.task.dto.UpdateTaskStatusRequest;
import com.example.task.entity.Task;
import com.example.task.entity.TaskPriority;
import com.example.task.entity.TaskStatus;
import com.example.task.exception.TaskNotFoundException;
import com.example.task.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Service
@Transactional
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public TaskResponse create(CreateTaskRequest request) {
        Task task = new Task(request.title().trim(), request.description(), request.priority());
        return TaskResponse.from(repository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll() {
        return repository.findAll().stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "tasks", key = "#p0", unless = "#result == null")
    public TaskResponse findById(UUID id) {
        log.info("############ THis get using Database and NOT Redis Cache #######");
        return TaskResponse.from(getTask(id));
    }
    private Task getTask(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public TaskResponse update(UUID id, UpdateTaskRequest request) {
        Task task = getTask(id);
        task.updateDetails(request.title().trim(), request.description(), request.priority());
        return TaskResponse.from(repository.save(task));
    }

    public TaskResponse updateStatus(UUID id, UpdateTaskStatusRequest request) {
        Task task = getTask(id);
        task.updateStatus(request.status());
        return TaskResponse.from(repository.save(task));
    }

    public void delete(UUID id) {
        Task task = getTask(id);
        repository.delete(task);
    }

    public Page<TaskResponse> findAll(
            TaskStatus status,
            TaskPriority priority,
            Pageable pageable) {

        Page<Task> tasks;

        if (status != null && priority != null) {
            tasks = repository.findByStatusAndPriority(
                    status, priority, pageable);
        } else if (status != null) {
            tasks = repository.findByStatus(status, pageable);
        } else if (priority != null) {
            tasks = repository.findByPriority(priority, pageable);
        } else {
            tasks = repository.findAll(pageable);
        }

        return tasks.map(TaskResponse::from);
    }
   /* private Task getTask(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found: " + id));
    }*/
}
