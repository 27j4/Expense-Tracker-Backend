package com.anshulp.zeta.expensetracker.controller;

import com.anshulp.zeta.expensetracker.dto.request.UpdateUserRequestDto;
import com.anshulp.zeta.expensetracker.dto.response.UserResponseDto;
import com.anshulp.zeta.expensetracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Get the profile of the currently authenticated user.
     * Endpoint: GET /api/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getMyProfile() {
        return ResponseEntity.ok(userService.getMyProfile());
    }

    /**
     * Update the profile of the currently authenticated user.
     * Endpoint: PUT /api/users/me
     */
    @PutMapping("/me")
    public ResponseEntity<UserResponseDto> updateProfile(@RequestBody UpdateUserRequestDto request) {
        return ResponseEntity.ok(userService.updateProfile(request));
    }
}