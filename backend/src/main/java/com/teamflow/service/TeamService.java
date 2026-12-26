package com.teamflow.service;

import com.teamflow.dto.TeamRequest;
import com.teamflow.dto.TeamResponse;
import com.teamflow.entity.Team;
import com.teamflow.entity.User;
import com.teamflow.repository.TeamRepository;
import com.teamflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.teamflow.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public TeamService(
            TeamRepository teamRepository,
            UserRepository userRepository) {

        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TeamResponse createTeam(TeamRequest request) {

        User manager = userRepository
                .findById(request.managerId())
                .orElseThrow(() ->
                        new RuntimeException("Manager not found"));

        Team team = new Team();

        team.setName(request.name());
        team.setDescription(request.description());
        team.setManager(manager);

        return convertToResponse(teamRepository.save(team));
    }

    public List<TeamResponse> getAllTeams() {

        return teamRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public Team getTeamById(Long id) {

        return teamRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Team not found"));
    }

    public TeamResponse getTeamResponseById(Long id) {

        return convertToResponse(getTeamById(id));
    }

    @Transactional
    public TeamResponse updateTeam(Long id, TeamRequest request) {

        Team team = getTeamById(id);

        User manager = userRepository
                .findById(request.managerId())
                .orElseThrow(() ->
                        new RuntimeException("Manager not found"));

        team.setName(request.name());
        team.setDescription(request.description());
        team.setManager(manager);

        return convertToResponse(teamRepository.save(team));
    }

    public void deleteTeam(Long id) {

        Team team = getTeamById(id);
        teamRepository.delete(team);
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