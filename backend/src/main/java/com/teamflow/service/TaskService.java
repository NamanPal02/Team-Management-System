package com.teamflow.service;

import com.teamflow.entity.Project;
import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.enums.TaskStatus;
import com.teamflow.repository.TaskRepository;
import com.teamflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final UserRepository userRepository;

    public TaskService(
            TaskRepository taskRepository,
            ProjectService projectService,
            UserRepository userRepository){

        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.userRepository = userRepository;
    }
    public Task createTask(Task task, Long projectId){
        Project project =
                projectService.getProjectById(projectId);

    task.setProject(project);

    return taskRepository.save(task);
    }

    public List<Task> getAllTasks(){
        return taskRepository.findAll();
    }
    public Task getTaskById(Long id){
        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));
    }

    @Transactional
    public Task assignTask(Long taskId, Long userId){
        Task task = getTaskById(taskId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
        task.setAssignedTo(user);

        return taskRepository.save(task);
    }
    @Transactional
    public Task updateTaskStatus(Long id, TaskStatus status){
        Task task = getTaskById(id);

        task.setStatus(status);

        return taskRepository.save(task);
    }
    public void deleteTask(Long id){
        Task task = getTaskById(id);

        taskRepository.delete(task);
        }

}
