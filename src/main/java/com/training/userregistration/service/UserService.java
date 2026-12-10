
package com.training.userregistration.service;

import java.util.List;
import java.util.Locale;

import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.training.userregistration.common.exception.DuplicateEmailException;
import com.training.userregistration.common.exception.ResourceNotFoundException;
import com.training.userregistration.dto.RegisterRequest;
import com.training.userregistration.dto.UpdateUserRequest;
import com.training.userregistration.dto.UserResponse;
import com.training.userregistration.model.Status;
import com.training.userregistration.model.User;
import com.training.userregistration.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTER USER
    public UserResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(
                    "An account with this email already exists");
        }

        User user = new User(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                passwordEncoder.encode(request.getPassword()),
                request.getMobileNumber(),
                Status.ACTIVE
        );

        return toResponse(userRepository.save(user));
    }

    // GET ALL USERS
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET USER BY ID
    public UserResponse getUserById(@NonNull String id) {

        return toResponse(findUser(id));
    }

    // UPDATE USER
    public UserResponse updateUser(
            @NonNull String id,
            UpdateUserRequest request) {

        User user = findUser(id);

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateEmailException(
                    "That email is already used by another user");
        }

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);
        user.setMobileNumber(request.getMobileNumber());
        user.setStatus(request.getStatus());

        return toResponse(userRepository.save(user));
    }

    // DELETE USER
    public void deleteUser(@NonNull String id) {

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "User not found with id: " + id);
        }

        userRepository.deleteById(id);
    }

    // FIND USER BY ID
    private User findUser(@NonNull String id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + id));
    }

    // NORMALIZE EMAIL
    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // CONVERT USER TO RESPONSE
    private UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getStatus()
        );
    }
}
