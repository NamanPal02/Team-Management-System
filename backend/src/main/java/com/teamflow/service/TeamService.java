package com.teamflow.service;

import com.teamflow.dto.TeamRequest;
import com.teamflow.dto.TeamResponse;
import com.teamflow.entity.Team;
import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import com.teamflow.repository.TeamRepository;
import com.teamflow.repository.UserRepository;
import com.teamflow.exception.ResourceNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.teamflow.repository.ProjectRepository;
import com.teamflow.repository.TeamMemberRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final ResourceAccessService accessService;
    private final ProjectRepository projectRepository;
    private final TeamMemberRepository teamMemberRepository;

    public TeamService(
            TeamRepository teamRepository,
            UserRepository userRepository,
            ResourceAccessService accessService,
            ProjectRepository projectRepository,
            TeamMemberRepository teamMemberRepository) {

        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.accessService = accessService;
        this.projectRepository = projectRepository;
        this.teamMemberRepository = teamMemberRepository;
    }

    @Transactional
    public TeamResponse createTeam(TeamRequest request) {

        Team team = new Team();

        mapRequest(team, request);

        return convertToResponse(teamRepository.save(team));
    }

    public List<TeamResponse> getAllTeams() {

        User currentUser = accessService.getCurrentUser();

        return teamRepository.findAll()
                .stream()
                .filter(team ->
                        accessService.canReadTeam(team, currentUser))
                .map(this::convertToResponse)
                .toList();
    }

    public Team getTeamById(Long id) {

        Team team = teamRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Team not found"));

        accessService.requireReadTeam(team);

        return team;
    }

    public TeamResponse getTeamResponseById(Long id) {

        return convertToResponse(getTeamById(id));
    }

    @Transactional
    public TeamResponse updateTeam(Long id, TeamRequest request) {

        Team team = getTeamById(id);

        accessService.requireManageTeam(team);

        mapRequest(team, request);

        return convertToResponse(teamRepository.save(team));
    }

    @Transactional
    public void deleteTeam(Long id) {

        accessService.requireAdmin();

        Team team = getTeamById(id);

        if (projectRepository.existsByTeam_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Delete team projects first");
        }

        if (teamMemberRepository.existsByTeam_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Remove team members first");
        }

        teamRepository.delete(team);
    }

    private void mapRequest(Team team, TeamRequest request) {

        User manager = userRepository.findById(request.managerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Manager not found"));

        if (manager.getRole() != Role.MANAGER) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected user must have MANAGER role");
        }

        User currentUser = accessService.getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN
                && !(currentUser.getRole() == Role.MANAGER
                && currentUser.getId().equals(manager.getId()))) {

            throw new AccessDeniedException(
                    "You cannot appoint this manager");
        }

        team.setName(request.name());
        team.setDescription(request.description());
        team.setManager(manager);
    }

    private TeamResponse convertToResponse(Team team) {

        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getDescription(),
                team.getManager().getId(),
                team.getManager().getName()
        );
    }
}