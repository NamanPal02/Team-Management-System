package com.teamflow.service;

import com.teamflow.dto.ProjectRequest;
import com.teamflow.dto.ProjectResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.Team;
import com.teamflow.repository.ProjectRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.teamflow.exception.ResourceNotFoundException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TeamService teamService;

    public ProjectService(
            ProjectRepository projectRepository,
            TeamService teamService) {

        this.projectRepository = projectRepository;
        this.teamService = teamService;
    }

    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {

        Project project = new Project();

        mapRequest(project, request);

        return convertToResponse(
                projectRepository.save(project));
    }

    public List<ProjectResponse> getAllProjects() {

        return projectRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public Project getProjectById(Long id) {

        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));
    }

    public ProjectResponse getProjectResponseById(Long id) {

        return convertToResponse(getProjectById(id));
    }

    @Transactional
    public ProjectResponse updateProject(
            Long id, ProjectRequest request) {

        Project project = getProjectById(id);

        mapRequest(project, request);

        return convertToResponse(
                projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long id) {

        projectRepository.delete(getProjectById(id));
    }

    private void mapRequest(
            Project project, ProjectRequest request) {

        if (request.startDate() != null &&
                request.endDate() != null &&
                request.endDate().isBefore(request.startDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date");
        }

        Team team = teamService.getTeamById(request.teamId());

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