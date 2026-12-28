package com.teamflow.service;

import com.teamflow.dto.UserResponse;
import com.teamflow.entity.*;
import com.teamflow.enums.Role;
import com.teamflow.exception.*;
import com.teamflow.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public TeamMemberService(
            TeamMemberRepository teamMemberRepository,
            TeamRepository teamRepository,
            UserRepository userRepository,
            TaskRepository taskRepository) {

        this.teamMemberRepository = teamMemberRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public UserResponse addMember(Long teamId, Long userId) {

        Team team = getTeam(teamId);
        validateManagerAccess(team);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.MEMBER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only users with MEMBER role can be added");
        }

        if (teamMemberRepository
                .existsByTeam_IdAndUser_Id(teamId, userId)) {

            throw new DuplicateResourceException(
                    "User is already a team member");
        }

        TeamMember teamMember = new TeamMember();
        teamMember.setTeam(team);
        teamMember.setUser(user);

        teamMemberRepository.save(teamMember);

        return convertToResponse(user);
    }

    public List<UserResponse> getMembers(Long teamId) {

        Team team = getTeam(teamId);
        User currentUser = getCurrentUser();

        boolean allowed =
                currentUser.getRole() == Role.ADMIN
                        || (currentUser.getRole() == Role.MANAGER
                        && team.getManager().getId()
                        .equals(currentUser.getId()))
                        || (currentUser.getRole() == Role.MEMBER
                        && teamMemberRepository
                        .existsByTeam_IdAndUser_Id(
                                teamId, currentUser.getId()));

        if (!allowed) {
            throw new AccessDeniedException("Access denied");
        }

        return teamMemberRepository.findByTeam_Id(teamId)
                .stream()
                .map(member -> convertToResponse(member.getUser()))
                .toList();
    }

    @Transactional
    public void removeMember(Long teamId, Long userId) {

        Team team = getTeam(teamId);
        validateManagerAccess(team);

        TeamMember member = teamMemberRepository
                .findByTeam_IdAndUser_Id(teamId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team member not found"));

        if (taskRepository
                .existsByProject_Team_IdAndAssignedTo_Id(
                        teamId, userId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reassign the user's tasks before removing them");
        }

        teamMemberRepository.delete(member);
    }

    private Team getTeam(Long teamId) {

        return teamRepository.findById(teamId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Team not found"));
    }

    private User getCurrentUser() {

        var authentication = SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Authenticated user not found"));
    }

    private void validateManagerAccess(Team team) {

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

    private UserResponse convertToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}