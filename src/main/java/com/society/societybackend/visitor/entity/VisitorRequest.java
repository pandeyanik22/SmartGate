package com.society.societybackend.visitor.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "visitor_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitorRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String visitorName;

    private String vehicleNumber;

    private String flatNo;

    @Enumerated(EnumType.STRING)
    private VisitorStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private LocalDateTime respondedAt;

    @Enumerated(EnumType.STRING)
    private VisitorType visitorType;

    @Column(unique = true, length = 10)
    private String qrToken;

    @Builder.Default
    private Boolean entered = false;

    private LocalDateTime enteredAt;

    @Column(nullable = true, length = 200)
    private String purpose;

    @Version
    private Long version;

}