package com.teamflow.service;

import com.teamflow.entity.User;
import com.teamflow.dto.UserResponse;
import com.teamflow.exception.ResourceNotFoundException;
import com.teamflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public List<UserResponse> getAllUsers(){

        return userRepository.findAll()
                .stream()
                .map(this :: convertToResponse)
                .toList();
    }

    public UserResponse getUserById(Long id){

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return convertToResponse(user);
    }

    private UserResponse convertToResponse(User user)
    {
            return new UserResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole()
            );
    }
}
