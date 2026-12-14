package com.teamflow.service;

import com.teamflow.dto.TaskRequest;
import com.teamflow.dto.TaskResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.enums.TaskStatus;
import com.teamflow.repository.TaskRepository;
import com.teamflow.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final UserRepository userRepository;

    public TaskService(
            TaskRepository taskRepository,
            ProjectService projectService,
            UserRepository userRepository) {

        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.userRepository = userRepository;
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {

        Task task = new Task();

        mapRequest(task, request);

        task.setStatus(TaskStatus.TODO);

        return convertToResponse(taskRepository.save(task));
    }

    public List<TaskResponse> getAllTasks() {

        return taskRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public Task getTaskById(Long id) {

        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found"));
    }

    public TaskResponse getTaskResponseById(Long id) {

        return convertToResponse(getTaskById(id));
    }

    @Transactional
    public TaskResponse updateTask(
            Long id, TaskRequest request) {

        Task task = getTaskById(id);

        mapRequest(task, request);

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse assignTask(Long taskId, Long userId) {

        Task task = getTaskById(taskId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        task.setAssignedTo(user);

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTaskStatus(
            Long id, TaskStatus status) {

        Task task = getTaskById(id);

        task.setStatus(status);

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {

        taskRepository.delete(getTaskById(id));
    }

    private void mapRequest(Task task, TaskRequest request) {

        Project project =
                projectService.getProjectById(request.projectId());

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setProject(project);
    }

    private TaskResponse convertToResponse(Task task) {

        User assignedUser = task.getAssignedTo();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getProject().getId(),
                task.getProject().getName(),
                assignedUser != null ? assignedUser.getId() : null,
                assignedUser != null ? assignedUser.getName() : null
        );
    }
}