package com.society.societybackend.admin.service;

import com.society.societybackend.admin.dto.*;
import com.society.societybackend.user.entity.Role;
import com.society.societybackend.user.entity.User;
import com.society.societybackend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
public class AdminService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public String createResident(
            CreateResidentRequestDto dto) {

        if (userRepository.findByPhone(dto.getPhone()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Phone number already exists"
            );

        }

        User resident = User.builder()
                .name(dto.getName())
                .phone(dto.getPhone())
                .password(passwordEncoder.encode(dto.getPassword()))
                .flatNo(dto.getFlatNo())
                .role(Role.RESIDENT)
                .active(true)
                .build();

        userRepository.save(resident);

        return "Resident created successfully";

    }

    public String createGuard(
            CreateGuardRequestDto dto) {

        if (userRepository.findByPhone(dto.getPhone()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Phone number already exists"
            );

        }

        User guard =
                User.builder()
                        .name(dto.getName())
                        .phone(dto.getPhone())
                        .password(
                                passwordEncoder.encode(
                                        dto.getPassword()
                                ))
                        .role(Role.GUARD)
                        .active(true)
                        .build();

        userRepository.save(guard);

        return "Guard created successfully";

    }

    public Page<UserResponseDto> getResidents(
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("name")
                );

        return userRepository
                .findByRoleAndActiveTrue(
                        Role.RESIDENT,
                        pageable
                )
                .map(user ->
                        UserResponseDto.builder()
                                .id(user.getId())
                                .name(user.getName())
                                .phone(user.getPhone())
                                .flatNo(user.getFlatNo())
                                .role(user.getRole())
                                .active(user.getActive())
                                .build());
    }

    public Page<UserResponseDto> getGuards(
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("name")
                );

        return userRepository
                .findByRoleAndActiveTrue(
                        Role.GUARD,
                        pageable
                )
                .map(user ->
                        UserResponseDto.builder()
                                .id(user.getId())
                                .name(user.getName())
                                .phone(user.getPhone())
                                .flatNo(user.getFlatNo())
                                .role(user.getRole())
                                .active(user.getActive())
                                .build());
    }

    public String updateUser(
            Long id,
            UpdateUserRequestDto dto) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        user.setName(dto.getName());
        user.setPhone(dto.getPhone());

        if (user.getRole() == Role.RESIDENT) {
            user.setFlatNo(dto.getFlatNo());
        }

        userRepository.save(user);

        return "User updated successfully";
    }

    public String deactivateUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));

        user.setActive(false);

        userRepository.save(user);

        return "User deactivated successfully";
    }

    public String activateUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));

        user.setActive(true);

        userRepository.save(user);

        return "User activated successfully";
    }

    public AdminDashboardResponseDto getDashboard() {

        return AdminDashboardResponseDto.builder()
                .residents(
                        userRepository.countByRole(Role.RESIDENT))
                .guards(
                        userRepository.countByRole(Role.GUARD))
                .activeUsers(
                        userRepository.countByActiveTrue())
                .inactiveUsers(
                        userRepository.countByActiveFalse())
                .build();

    }
}