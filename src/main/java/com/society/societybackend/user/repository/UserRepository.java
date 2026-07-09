package com.society.societybackend.user.repository;

import com.society.societybackend.user.entity.Role;
import com.society.societybackend.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);
    Optional<User> findByFlatNo(String flatNo);
    List<User> findAllByFlatNo(String flatNo);
    Page<User> findByRoleAndActiveTrue(
            Role role,
            Pageable pageable);
    Optional<User> findByPhoneAndActiveTrue(String phone);
    long countByRole(Role role);

    long countByActiveTrue();

    long countByActiveFalse();
}