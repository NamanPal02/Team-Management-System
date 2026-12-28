package com.teamflow.service;

import com.teamflow.entity.Team;
import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import com.teamflow.repository.TeamMemberRepository;
import com.teamflow.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ResourceAccessService {

    private final UserRepository userRepository;
    private final TeamMemberRepository teamMemberRepository;

    public ResourceAccessService(
            UserRepository userRepository,
            TeamMemberRepository teamMemberRepository) {

        this.userRepository = userRepository;
        this.teamMemberRepository = teamMemberRepository;
    }

    public User getCurrentUser() {

        var authentication = SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException("User not found"));
    }

    public boolean canReadTeam(Team team, User user) {

        return switch (user.getRole()) {

            case ADMIN -> true;

            case MANAGER -> team.getManager().getId()
                    .equals(user.getId());

            case MEMBER -> teamMemberRepository
                    .existsByTeam_IdAndUser_Id(
                            team.getId(), user.getId());
        };
    }

    public void requireReadTeam(Team team) {

        if (!canReadTeam(team, getCurrentUser())) {
            throw new AccessDeniedException(
                    "You cannot access this team");
        }
    }

    public void requireManageTeam(Team team) {

        User user = getCurrentUser();

        if (user.getRole() == Role.ADMIN) {
            return;
        }

        if (user.getRole() == Role.MANAGER
                && team.getManager().getId().equals(user.getId())) {
            return;
        }

        throw new AccessDeniedException(
                "You cannot manage this team");
    }

    public void requireAdmin() {

        if (getCurrentUser().getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "Administrator access required");
        }
    }
}