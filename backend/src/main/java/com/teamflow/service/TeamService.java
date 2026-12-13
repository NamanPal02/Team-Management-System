package com.teamflow.service;

import com.teamflow.entity.Team;
import com.teamflow.repository.TeamRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TeamService {
    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository){
        this.teamRepository = teamRepository;
    }
    public Team createTeam (Team team){
        return teamRepository.save (team);
    }

    public List<Team> getAllTeams(){
        return teamRepository.findAll();
    }

    public Team getTeamById(Long id){
        return teamRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Team not found"));
    }

    public void deleteTeam(Long id){
        Team team = getTeamById(id);
        teamRepository.delete(team);
    }
}
