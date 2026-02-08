package com.anshulp.zeta.expensetracker.service;

import com.anshulp.zeta.expensetracker.dto.request.UpdateUserRequestDto;
import com.anshulp.zeta.expensetracker.dto.response.UserResponseDto;
import com.anshulp.zeta.expensetracker.entity.User;
import com.anshulp.zeta.expensetracker.exception.UserNotFoundException;
import com.anshulp.zeta.expensetracker.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private String getCurrentUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public UserResponseDto getMyProfile() {
        User user = userRepository.findByEmail(getCurrentUserEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserResponseDto(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    @Transactional
    public UserResponseDto updateProfile(UpdateUserRequestDto request) {
        User user = userRepository.findByEmail(getCurrentUserEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // 1. Update Name
        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }

        // 2. Update Email with check
        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(user.getEmail())) {
            User existingUser = userRepository.findByEmail(request.getEmail())
                    .orElse(null);
            if (existingUser != null) {
                throw new IllegalArgumentException("Email already in use");
            }
            user.setEmail(request.getEmail());
            // Note: Frontend must be notified to clear token and re-login
        }

        // Password updates should ideally be handled in a separate 'changePassword' method
        // requiring the current password for verification.

        User savedUser = userRepository.save(user);
        return new UserResponseDto(savedUser.getId(), savedUser.getName(), savedUser.getEmail(), savedUser.getRole());
    }
}