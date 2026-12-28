package com.teamflow.service;

import com.teamflow.dto.UserResponse;
import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import com.teamflow.exception.ResourceNotFoundException;
import com.teamflow.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TaskRepository taskRepository;
    private final ResourceAccessService accessService;

    public UserService(
            UserRepository userRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            TaskRepository taskRepository,
            ResourceAccessService accessService) {

        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.taskRepository = taskRepository;
        this.accessService = accessService;
    }

    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {

        return convertToResponse(findUser(id));
    }

    @Transactional
    public UserResponse updateUserRole(Long id, Role role) {

        accessService.requireAdmin();

        User user = findUser(id);
        User currentUser = accessService.getCurrentUser();

        if (user.getRole() == role) {
            return convertToResponse(user);
        }

        if (currentUser.getId().equals(id)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot change your own role");
        }

        if (role != Role.MANAGER
                && teamRepository.existsByManager_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is currently managing teams");
        }

        if (role != Role.MEMBER
                && (teamMemberRepository.existsByUser_Id(id)
                || taskRepository.existsByAssignedTo_Id(id))) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Remove team memberships and task assignments first");
        }

        user.setRole(role);

        return convertToResponse(userRepository.save(user));
    }

    private User findUser(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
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