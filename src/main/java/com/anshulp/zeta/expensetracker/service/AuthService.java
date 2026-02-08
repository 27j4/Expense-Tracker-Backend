package com.anshulp.zeta.expensetracker.service;

import com.anshulp.zeta.expensetracker.dto.request.LoginRequestDto;
import com.anshulp.zeta.expensetracker.dto.request.SignupRequestDto;
import com.anshulp.zeta.expensetracker.dto.response.AuthResponseDto;
import com.anshulp.zeta.expensetracker.entity.User;
import com.anshulp.zeta.expensetracker.repository.UserRepository;
import com.anshulp.zeta.expensetracker.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponseDto signup(SignupRequestDto signupRequestDto) {
        if (userRepository.findByEmail(signupRequestDto.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists with email: " + signupRequestDto.getEmail());
        }

        User user = new User();
        user.setEmail(signupRequestDto.getEmail());
        user.setName(signupRequestDto.getName());
        user.setPassword(passwordEncoder.encode(signupRequestDto.getPassword()));
        user.setRole("USER");
        user.setEnabled(true);

        userRepository.save(user);

        // Standardized to use Email
        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponseDto(token);
    }

    public AuthResponseDto login(LoginRequestDto loginRequestDto) {
        log.info("Attempting login for user: {}", loginRequestDto.getEmail());

        // 1. Authenticate (Checks email and password)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getEmail(),
                        loginRequestDto.getPassword()
                )
        );

        // 2. Since authentication passed, we know the user exists.
        // We can use the email directly from the request to generate the token.
        User user = userRepository.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(() -> new RuntimeException("User record not found after authentication"));

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponseDto(token);
    }
}