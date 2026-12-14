package com.teamflow.service;

import com.teamflow.entity.Project;
import com.teamflow.entity.Team;
import com.teamflow.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TeamService teamService;

    public ProjectService(
            ProjectRepository projectRepository,
            TeamService teamService){

        this.projectRepository = projectRepository;
        this.teamService = teamService;
    }

    public Project createProject(Project project, Long teamId){

        Team team = teamService.getTeamById(teamId);

        project.setTeam(team);

        return projectRepository.save(project);
    }

    public List<Project> getAllProjects(){
        return projectRepository.findAll();
    }

    public Project getProjectById(Long id){
        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Project not found"));
    }
    public void deleteProject(Long id){
        Project project = getProjectById(id);
        projectRepository.delete(project);
    }
}
