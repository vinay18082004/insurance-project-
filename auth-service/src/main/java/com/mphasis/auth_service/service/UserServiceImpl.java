
package com.mphasis.auth_service.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;
import com.mphasis.auth_service.entity.User;
import com.mphasis.auth_service.dto.LoginRequest;
import com.mphasis.auth_service.dto.LoginResponse;
import com.mphasis.auth_service.dto.RegisterRequest;
import com.mphasis.auth_service.dto.RegisterResponse;
import com.mphasis.auth_service.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserServiceImpl(UserRepository userRepository,PasswordEncoder passwordEncoder,JwtService jwtService) {

    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
}

    @Override
    public RegisterResponse registerUser(RegisterRequest request) {

        // Check whether the email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        
        }

        // Create a new user
        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        // Hash the password before saving
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));

        user.setEnabled(true);
        user.setEmailVerified(false);

        // Save the user in the database
        User savedUser = userRepository.save(user);

        // Prepare the registration response
        RegisterResponse response = new RegisterResponse();

        response.setId(savedUser.getId());
        response.setFullName(savedUser.getFullName());
        response.setEmail(savedUser.getEmail());
        response.setMessage("User registered successfully");

        return response;
    }

    @Override
    public LoginResponse loginUser(LoginRequest request) {

        // Find the user using the email
        User user = userRepository.findByEmail(
                request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        // Verify the password
        boolean validPassword = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash());

        if (!validPassword) {
            throw new RuntimeException("Invalid email or password");
        }

        // Prepare the login response
        LoginResponse response = new LoginResponse();

        response.setEmail(user.getEmail());
        response.setRoles(
            user.getRoles()
                .stream()
                .map(role -> String.valueOf(role.getName()))
                .collect(Collectors.toList())
            );

        response.setToken(jwtService.generateToken(user));
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpirationMs() / 1000);

        return response;
    }
}
