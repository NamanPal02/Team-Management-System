package com.teamflow.service;

import com.teamflow.dto.ProjectRequest;
import com.teamflow.dto.ProjectResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.Team;
import com.teamflow.entity.User;
import com.teamflow.repository.ProjectRepository;
import com.teamflow.repository.TaskRepository;
import com.teamflow.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TeamService teamService;
    private final TaskRepository taskRepository;
    private final ResourceAccessService accessService;

    public ProjectService(
            ProjectRepository projectRepository,
            TeamService teamService,
            TaskRepository taskRepository,
            ResourceAccessService accessService) {

        this.projectRepository = projectRepository;
        this.teamService = teamService;
        this.taskRepository = taskRepository;
        this.accessService = accessService;
    }

    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {

        Project project = new Project();

        mapRequest(project, request);

        return convertToResponse(projectRepository.save(project));
    }

    public List<ProjectResponse> getAllProjects() {

        User currentUser = accessService.getCurrentUser();

        return projectRepository.findAll()
                .stream()
                .filter(project -> accessService.canReadTeam(
                        project.getTeam(), currentUser))
                .map(this::convertToResponse)
                .toList();
    }

    public Project getProjectById(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"));

        accessService.requireReadTeam(project.getTeam());

        return project;
    }

    public ProjectResponse getProjectResponseById(Long id) {

        return convertToResponse(getProjectById(id));
    }

    @Transactional
    public ProjectResponse updateProject(
            Long id, ProjectRequest request) {

        Project project = getProjectById(id);

        accessService.requireManageTeam(project.getTeam());

        if (!project.getTeam().getId().equals(request.teamId())
                && taskRepository.existsByProject_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot move a project containing tasks");
        }

        mapRequest(project, request);

        return convertToResponse(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long id) {

        Project project = getProjectById(id);

        accessService.requireManageTeam(project.getTeam());

        if (taskRepository.existsByProject_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Delete project tasks first");
        }

        projectRepository.delete(project);
    }

    private void mapRequest(
            Project project, ProjectRequest request) {

        if (request.startDate() != null
                && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date");
        }

        Team team = teamService.getTeamById(request.teamId());

        accessService.requireManageTeam(team);

        project.setName(request.name());
        project.setDescription(request.description());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setTeam(team);
    }

    private ProjectResponse convertToResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStartDate(),
                project.getEndDate(),
                project.getTeam().getId(),
                project.getTeam().getName()
        );
    }
}