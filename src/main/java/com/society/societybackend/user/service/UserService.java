package com.society.societybackend.user.service;

import com.society.societybackend.auth.entity.BlacklistedToken;
import com.society.societybackend.auth.repository.TokenBlacklistRepository;
import com.society.societybackend.auth.service.JwtService;
import com.society.societybackend.user.dto.*;
import com.society.societybackend.user.entity.Role;
import com.society.societybackend.user.entity.User;
import com.society.societybackend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    public void register(RegisterRequest request) {

        User user = User.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .flatNo(request.getFlatNo())
                .role(request.getRole())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);
    }


    public LoginResponse login(LoginRequest request) {

        User user = userRepository
                .findByPhoneAndActiveTrue(request.getPhone())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid phone number or password"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid phone number or password");
        }

        String token =
                jwtService.generateToken(
                        user.getPhone());

        return new LoginResponse(
                token,
                user.getRole().name()
        );
    }

    public void logout(String token) {

        if (tokenBlacklistRepository.existsByToken(token)) {
            return;
        }

        LocalDateTime expiresAt =
                LocalDateTime.ofInstant(
                        jwtService.extractExpiration(token).toInstant(),
                        ZoneId.systemDefault());

        tokenBlacklistRepository.save(
                BlacklistedToken.builder()
                        .token(token)
                        .expiresAt(expiresAt)
                        .build());
    }

    public List<UserResponse> getByFlatNo(String flatNo) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        User requester =
                userRepository.findByPhone(authentication.getName())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        boolean isPrivileged =
                requester.getRole() == Role.GUARD
                        || requester.getRole() == Role.ADMIN;

        if (!isPrivileged
                && !flatNo.equals(requester.getFlatNo())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view your own flat");
        }

        List<User> users =
                userRepository.findAllByFlatNo(flatNo);

        if (users.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Flat not found");
        }

        return users.stream()
                .map(user -> UserResponse.builder()
                        .name(user.getName())
                        .phone(user.getPhone())
                        .flatNo(user.getFlatNo())
                        .role(user.getRole())
                        .build())
                .toList();
    }

    public UserProfileResponse getMyProfile(String phone) {

        User user = userRepository.findByPhoneAndActiveTrue(phone)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));

        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getPhone(),
                user.getFlatNo(),
                user.getRole().name()
        );
    }
}