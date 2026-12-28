package com.teamflow.service;

import com.teamflow.dto.TaskRequest;
import com.teamflow.dto.TaskResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import com.teamflow.enums.TaskStatus;
import com.teamflow.repository.*;
import com.teamflow.exception.ResourceNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final UserRepository userRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ResourceAccessService accessService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectService projectService,
            UserRepository userRepository,
            TeamMemberRepository teamMemberRepository,
            ResourceAccessService accessService) {

        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.userRepository = userRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.accessService = accessService;
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {

        Task task = new Task();

        mapRequest(task, request);

        task.setStatus(TaskStatus.TODO);

        return convertToResponse(taskRepository.save(task));
    }

    public List<TaskResponse> getAllTasks() {

        User currentUser = accessService.getCurrentUser();

        List<Task> tasks;

        if (currentUser.getRole() == Role.MEMBER) {

            tasks = taskRepository.findByAssignedToId(
                    currentUser.getId());

        } else {

            tasks = taskRepository.findAll();
        }

        return tasks.stream()
                .filter(task -> accessService.canReadTeam(
                        task.getProject().getTeam(), currentUser))
                .map(this::convertToResponse)
                .toList();
    }

    public Task getTaskById(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found"));

        validateTaskAccess(task);

        return task;
    }

    public TaskResponse getTaskResponseById(Long id) {

        return convertToResponse(getTaskById(id));
    }

    @Transactional
    public TaskResponse updateTask(
            Long id, TaskRequest request) {

        Task task = getTaskById(id);

        accessService.requireManageTeam(
                task.getProject().getTeam());

        mapRequest(task, request);

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse assignTask(Long taskId, Long userId) {

        Task task = getTaskById(taskId);

        accessService.requireManageTeam(
                task.getProject().getTeam());

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));

        validateAssignee(user, task.getProject());

        task.setAssignedTo(user);

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse unassignTask(Long taskId) {

        Task task = getTaskById(taskId);

        accessService.requireManageTeam(
                task.getProject().getTeam());

        task.setAssignedTo(null);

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

        Task task = getTaskById(id);

        accessService.requireManageTeam(
                task.getProject().getTeam());

        taskRepository.delete(task);
    }

    private void validateTaskAccess(Task task) {

        User currentUser = accessService.getCurrentUser();

        if (!accessService.canReadTeam(
                task.getProject().getTeam(), currentUser)) {

            throw new AccessDeniedException(
                    "You cannot access this task");
        }

        if (currentUser.getRole() == Role.MEMBER) {

            User assignedUser = task.getAssignedTo();

            if (assignedUser == null
                    || !assignedUser.getId()
                    .equals(currentUser.getId())) {

                throw new AccessDeniedException(
                        "You cannot access this task");
            }
        }
    }

    private void validateAssignee(User user, Project project) {

        if (user.getRole() != Role.MEMBER) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tasks can only be assigned to members");
        }

        if (!teamMemberRepository.existsByTeam_IdAndUser_Id(
                project.getTeam().getId(), user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User does not belong to the project team");
        }
    }

    private void mapRequest(Task task, TaskRequest request) {

        Project project = projectService
                .getProjectById(request.projectId());

        accessService.requireManageTeam(project.getTeam());

        if (task.getAssignedTo() != null) {
            validateAssignee(task.getAssignedTo(), project);
        }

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