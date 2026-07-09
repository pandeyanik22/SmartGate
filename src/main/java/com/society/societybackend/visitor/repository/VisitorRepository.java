package com.society.societybackend.visitor.repository;

import com.society.societybackend.visitor.entity.VisitorRequest;
import com.society.societybackend.visitor.entity.VisitorStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VisitorRepository
        extends JpaRepository<VisitorRequest, Long>,
        JpaSpecificationExecutor<VisitorRequest> {
    List<VisitorRequest> findByFlatNo(String flatNo);
    List<VisitorRequest> findAllByOrderByCreatedAtDesc();
    List<VisitorRequest> findByCreatedAtAfter(
            LocalDateTime startOfDay);
    long countByStatus(VisitorStatus status);

    long count();

    Optional<VisitorRequest> findByQrToken(
            String qrToken
    );
}