package com.teamflow.service;


import com.teamflow.dto.AuthResponse;
import com.teamflow.dto.LoginRequest;
import com.teamflow.dto.RegisterRequest;
import com.teamflow.dto.UserResponse;
import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import com.teamflow.repository.UserRepository;
import com.teamflow.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.teamflow.security.CustomUserDetailsService;
import com.teamflow.exception.DuplicateResourceException;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomUserDetailsService userDetailsService){

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){

            throw new DuplicateResourceException(
                    "Email already registered");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.MEMBER);

        User savedUser = userRepository.save(user);

        return generateAuthResponse(savedUser);

    }

    public AuthResponse login(LoginRequest request){

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password"));

        if(!passwordEncoder.matches(
                request.getPassword(),

                user.getPassword())){

            throw new BadCredentialsException(
                    "Invalid email or password");
        }

        return generateAuthResponse(user);

    }
    private AuthResponse generateAuthResponse(User user){
        UserDetails userDetails = userDetailsService.loadUserByUsername(
                user.getEmail());

        String token = jwtService.generateToken(userDetails);

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );

        return new AuthResponse(token, userResponse);
    }
 }
