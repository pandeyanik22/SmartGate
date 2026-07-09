package com.society.societybackend.visitor.service;

import com.society.societybackend.auth.service.JwtService;
import com.society.societybackend.notification.entity.NotificationType;
import com.society.societybackend.notification.service.NotificationService;
import com.society.societybackend.user.entity.Role;
import com.society.societybackend.user.entity.User;
import com.society.societybackend.user.repository.UserRepository;
import com.society.societybackend.visitor.dto.*;
import com.society.societybackend.visitor.entity.VisitorRequest;
import com.society.societybackend.visitor.entity.VisitorStatus;
import com.society.societybackend.visitor.entity.VisitorType;
import com.society.societybackend.visitor.qr.QrCodeService;
import com.society.societybackend.visitor.qr.QrTokenService;
import com.society.societybackend.visitor.repository.VisitorRepository;
import com.society.societybackend.visitor.specification.VisitorSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class VisitorService {

    private final SimpMessagingTemplate messagingTemplate;
    private final VisitorRepository visitorRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final QrCodeService qrCodeService;
    private final JwtService jwtService;
    private final QrTokenService qrTokenService;

    public Long createVisitorRequest(
            VisitorRequestDto request) {

        VisitorRequest visitorRequest =
                VisitorRequest.builder()
                        .visitorName(request.getVisitorName())
                        .vehicleNumber(request.getVehicleNumber())
                        .purpose(request.getPurpose())   // <-- Add this
                        .flatNo(request.getFlatNo())
                        .visitorType(VisitorType.UNEXPECTED)
                        .status(VisitorStatus.PENDING)
                        .createdAt(LocalDateTime.now())
                        .expiresAt(LocalDateTime.now().plusHours(1))
                        .build();

        VisitorRequest savedVisitor =
                visitorRepository.save(visitorRequest);

        publishVisitorUpdate(savedVisitor);

        List<User> residents =
                userRepository.findAllByFlatNo(request.getFlatNo());

        for (User resident : residents) {

            notificationService.createNotification(
                    resident.getPhone(),
                    "Visitor Waiting",
                    savedVisitor.getVisitorName() +
                            " is waiting at the gate.\nPurpose: " +
                            savedVisitor.getPurpose(),
                    NotificationType.VISITOR_REQUEST
            );
        }

        return savedVisitor.getId();
    }

    public String approve(Long id) {

        VisitorRequest request =
                visitorRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Request not found"));

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        String phone =
                authentication.getName();

        User loggedInResident =
                userRepository.findByPhone(phone)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        if (!request.getFlatNo()
                .equals(loggedInResident.getFlatNo())){

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can manage only your own visitors");
        }
        if (request.getStatus()
                == VisitorStatus.APPROVED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request already approved");
        }

        if (request.getStatus()
                == VisitorStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request already rejected");
        }

        if (request.getStatus()
                == VisitorStatus.EXPIRED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request expired");
        }

        if (LocalDateTime.now()
                .isAfter(request.getExpiresAt())) {

            request.setStatus(
                    VisitorStatus.EXPIRED);

            visitorRepository.save(request);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request expired");
        }

        request.setStatus(
                VisitorStatus.APPROVED);

        request.setRespondedAt(
                LocalDateTime.now());

        visitorRepository.save(request);

        publishVisitorUpdate(request);
        notificationService.createNotification(
                loggedInResident.getPhone(),
                "Visitor Approved",
                request.getVisitorName() +
                        " has been approved.",
                NotificationType.VISITOR_APPROVED
        );

        return "Approved";
    }

    public String reject(Long id) {

        VisitorRequest request =
                visitorRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Request not found"));
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone =
                authentication.getName();

        User loggedInResident =
                userRepository.findByPhone(phone)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        if (!request.getFlatNo()
                .equals(loggedInResident.getFlatNo())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can manage only your own visitors");
        }
        if (request.getStatus()
                == VisitorStatus.APPROVED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request already approved");
        }

        if (request.getStatus()
                == VisitorStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request already rejected");
        }

        if (request.getStatus()
                == VisitorStatus.EXPIRED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request expired");
        }

        if (LocalDateTime.now()
                .isAfter(request.getExpiresAt())) {

            request.setStatus(
                    VisitorStatus.EXPIRED);

            visitorRepository.save(request);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request expired");
        }

        request.setStatus(
                VisitorStatus.REJECTED);

        request.setRespondedAt(
                LocalDateTime.now());

        visitorRepository.save(request);
        publishVisitorUpdate(request);
        notificationService.createNotification(
                loggedInResident.getPhone(),
                "Visitor Rejected",
                request.getVisitorName() +
                        " was rejected.",
                NotificationType.VISITOR_REJECTED
        );

        return "Rejected";
    }

    public VisitorResponseDto getVisitor(Long id) {

        VisitorRequest visitor =
                visitorRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Request not found"));

        assertCanViewVisitor(visitor);

        return VisitorResponseDto.builder()
                .id(visitor.getId())
                .visitorName(visitor.getVisitorName())
                .vehicleNumber(visitor.getVehicleNumber())
                .flatNo(visitor.getFlatNo())
                .status(visitor.getStatus())
                .build();
    }

    public List<VisitorSummaryDto> getMyVisitors() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone =
                authentication.getName();

        User resident =
                userRepository.findByPhone(phone)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        return visitorRepository
                .findByFlatNo(
                        resident.getFlatNo())
                .stream()
                .map(visitor ->
                        VisitorSummaryDto.builder()
                                .id(visitor.getId())
                                .visitorName(
                                        visitor.getVisitorName())
                                .vehicleNumber(
                                        visitor.getVehicleNumber())
                                .status(
                                        visitor.getStatus())
                                .createdAt(visitor.getCreatedAt())
                                .build())
                .toList();
    }

    public Page<VisitorDashboardDto> getTodayVisitors(
            int page,
            int size,
            String flatNo,
            String visitorName,
            VisitorStatus status,
            LocalDate date
    ){
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Specification<VisitorRequest> specification =
                Specification
                        .where(VisitorSpecification.hasFlatNo(flatNo))
                        .and(VisitorSpecification.hasVisitorName(visitorName))
                        .and(VisitorSpecification.hasStatus(status))
                        .and(VisitorSpecification.hasDate(date));

        Page<VisitorRequest> visitors =
                visitorRepository.findAll(
                        specification,
                        pageable
                );

        return visitors.map(visitor ->
                VisitorDashboardDto.builder()
                        .id(visitor.getId())
                        .visitorName(visitor.getVisitorName())
                        .vehicleNumber(visitor.getVehicleNumber())
                        .flatNo(visitor.getFlatNo())
                        .status(visitor.getStatus())
                        .createdAt(visitor.getCreatedAt())
                        .build()
        );
    }

    public GuardDashboardDto getDashboard() {

        return GuardDashboardDto.builder()
                .totalVisitors(
                        visitorRepository.count())
                .pendingVisitors(
                        visitorRepository.countByStatus(
                                VisitorStatus.PENDING))
                .approvedVisitors(
                        visitorRepository.countByStatus(
                                VisitorStatus.APPROVED))
                .rejectedVisitors(
                        visitorRepository.countByStatus(
                                VisitorStatus.REJECTED))
                .expiredVisitors(
                        visitorRepository.countByStatus(
                                VisitorStatus.EXPIRED))
                .build();
    }

    public PreApprovedVisitorResponseDto createPreApprovedVisitor(
            PreApprovedVisitorRequestDto dto) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone = authentication.getName();

        User resident =
                userRepository.findByPhone(phone)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        VisitorRequest visitor =
                VisitorRequest.builder()
                        .visitorName(dto.getVisitorName())
                        .vehicleNumber(dto.getVehicleNumber())
                        .flatNo(resident.getFlatNo())
                        .visitorType(VisitorType.PRE_APPROVED)
                        .status(VisitorStatus.APPROVED)
                        .createdAt(LocalDateTime.now())
                        .expiresAt(LocalDateTime.now().plusHours(4))
                        .entered(false)
                        .build();

        visitor = visitorRepository.save(visitor);

        String qrToken =
                qrTokenService.generateQrToken();

        visitor.setQrToken(qrToken);

        visitor = visitorRepository.save(visitor);

        String qrImage =
                qrCodeService.generateQrCode(qrToken);

        notificationService.createNotification(
                resident.getPhone(),
                "Visitor Pass Generated",
                "QR pass created for "
                        + visitor.getVisitorName(),
                NotificationType.PRE_APPROVED_CREATED
        );

        return PreApprovedVisitorResponseDto
                .builder()
                .visitorId(visitor.getId())
                .qrImage(qrImage)
                .message("Pre-approved visitor created successfully.")
                .build();
    }

    public String getVisitorStatus(Long id) {

        VisitorRequest visitor = visitorRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Visitor not found"));

        assertCanViewVisitor(visitor);

        return visitor.getStatus().name();
    }

    private void assertCanViewVisitor(VisitorRequest visitor) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String phone = authentication.getName();

        User requester =
                userRepository.findByPhone(phone)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        boolean isPrivileged =
                requester.getRole() == Role.GUARD
                        || requester.getRole() == Role.ADMIN;

        if (!isPrivileged
                && !visitor.getFlatNo().equals(requester.getFlatNo())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view visitors for your own flat");
        }
    }

    private void publishVisitorUpdate(VisitorRequest visitor) {

        messagingTemplate.convertAndSend(
                "/topic/visitor-status",
                new VisitorStatusUpdate(
                        visitor.getId(),
                        visitor.getVisitorName(),
                        visitor.getStatus().name()
                )
        );
    }

    public VerifyQrResponseDto verifyQr(
            VerifyQrRequestDto dto) {

        String token = dto.getQrToken();

        // Validate JWT
        if (!jwtService.isValid(token)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid QR Code");
        }


        String qrToken =
                dto.getQrToken();

        VisitorRequest visitor =
                visitorRepository
                        .findByQrToken(qrToken)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Invalid QR Code"));

        // Ensure QR matches the latest generated QR
        if (!token.equals(visitor.getQrToken())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "QR Code does not match");
        }

        // Visitor must be approved
        if (visitor.getStatus() != VisitorStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Visitor is not approved");
        }

        // Check expiry
        if (visitor.getExpiresAt() == null ||
                visitor.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "QR Code has expired");
        }

        // Prevent duplicate entry
        if (Boolean.TRUE.equals(visitor.getEntered())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Visitor has already entered");
        }

        // Mark visitor entered
        visitor.setEntered(true);
        visitor.setEnteredAt(LocalDateTime.now());

        visitor = visitorRepository.save(visitor);

        // Notify all residents of the flat
        List<User> residents =
                userRepository.findAllByFlatNo(visitor.getFlatNo());

        for (User resident : residents) {

            notificationService.createNotification(
                    resident.getPhone(),
                    "Visitor Entered",
                    visitor.getVisitorName()
                            + " has entered the society.",
                    NotificationType.VISITOR_ENTERED
            );

        }

        // Notify Guard Dashboard / Resident Dashboard via WebSocket
        messagingTemplate.convertAndSend(
                "/topic/visitor-status",
                VisitorStatusUpdate.builder()
                        .visitorId(visitor.getId())
                        .status(visitor.getStatus().name())
                        .build()
        );

        return VerifyQrResponseDto
                .builder()
                .message("Visitor Entry Successful")
                .visitorId(visitor.getId())
                .visitorName(visitor.getVisitorName())
                .vehicleNumber(visitor.getVehicleNumber())
                .flatNo(visitor.getFlatNo())
                .status(visitor.getStatus().name())
                .enteredAt(visitor.getEnteredAt())
                .build();
    }
}