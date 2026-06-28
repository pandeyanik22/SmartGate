package com.society.societybackend.user.repository;

import com.society.societybackend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);
    Optional<User> findByFlatNo(String flatNo);
    List<User> findAllByFlatNo(String flatNo);
}