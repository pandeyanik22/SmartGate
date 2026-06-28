package com.society.societybackend.visitor.service;

import com.society.societybackend.notification.service.NotificationService;
import com.society.societybackend.user.entity.User;
import com.society.societybackend.user.repository.UserRepository;
import com.society.societybackend.visitor.dto.*;
import com.society.societybackend.visitor.entity.VisitorRequest;
import com.society.societybackend.visitor.entity.VisitorStatus;
import com.society.societybackend.visitor.entity.VisitorType;
import com.society.societybackend.visitor.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

    private final VisitorRepository visitorRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    public Long createVisitorRequest(
            VisitorRequestDto request) {

        VisitorRequest visitorRequest =
                VisitorRequest.builder()
                        .visitorName(request.getVisitorName())
                        .vehicleNumber(request.getVehicleNumber())
                        .flatNo(request.getFlatNo())
                        .visitorType(
                                VisitorType.UNEXPECTED)
                        .status(
                                VisitorStatus.PENDING)
                        .createdAt(
                                LocalDateTime.now())
                        .expiresAt(
                                LocalDateTime.now()
                                        .plusHours(1))
                        .build();

        VisitorRequest savedVisitor =
                visitorRepository.save(visitorRequest);
        List<User> residents =
                userRepository.findAllByFlatNo(
                        request.getFlatNo());

        for (User resident : residents) {

            notificationService.createNotification(
                    resident.getPhone(),
                    "Visitor " +
                            request.getVisitorName() +
                            " is waiting for approval.");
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
        notificationService.createNotification(
                loggedInResident.getPhone(),
                "Visitor " +
                        request.getVisitorName() +
                        " approved.");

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
        notificationService.createNotification(
                loggedInResident.getPhone(),
                "Visitor " +
                        request.getVisitorName() +
                        " rejected.");

        return "Rejected";
    }

    public VisitorResponseDto getVisitor(Long id) {

        VisitorRequest visitor =
                visitorRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Request not found"));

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
                                .build())
                .toList();
    }

    public List<VisitorDashboardDto> getTodayVisitors() {
        LocalDateTime startOfDay =
                LocalDate.now()
                        .atStartOfDay();
        return visitorRepository
                .findByCreatedAtAfter(startOfDay)
                .stream()
                .map(visitor ->
                        VisitorDashboardDto.builder()
                                .id(visitor.getId())
                                .visitorName(visitor.getVisitorName())
                                .vehicleNumber(visitor.getVehicleNumber())
                                .flatNo(visitor.getFlatNo())
                                .status(visitor.getStatus())
                                .build())
                .toList();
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

        String phone =
                authentication.getName();

        User resident =
                userRepository.findByPhone(phone)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"));

        String otp = String.valueOf(
                100000 +
                        new Random().nextInt(900000));

        VisitorRequest visitor =
                VisitorRequest.builder()
                        .visitorName(
                                dto.getVisitorName())
                        .vehicleNumber(
                                dto.getVehicleNumber())
                        .flatNo(
                                resident.getFlatNo())
                        .visitorType(
                                VisitorType.PRE_APPROVED)
                        .status(
                                VisitorStatus.APPROVED)
                        .otp(otp)
                        .createdAt(
                                LocalDateTime.now())
                        .expiresAt(
                                LocalDateTime.now()
                                        .plusHours(4))
                        .build();

        visitor = visitorRepository.save(visitor);
        notificationService.createNotification(
                resident.getPhone(),
                "Pre-approved visitor "
                        + dto.getVisitorName()
                        + " created. OTP: "
                        + otp);
        return PreApprovedVisitorResponseDto
                .builder()
                .visitorId(visitor.getId())
                .otp(otp)
                .message(
                        "Visitor Pre Approved")
                .build();
    }

    public String verifyOtp(
            VerifyOtpRequestDto dto) {

        VisitorRequest visitor =
                visitorRepository.findById(
                                dto.getVisitorId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Visitor not found"));

        if (visitor.getVisitorType()
                != VisitorType.PRE_APPROVED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OTP not required for this visitor");
        }

        if (visitor.getStatus()
                != VisitorStatus.APPROVED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Visitor not approved");
        }

        if (!visitor.getOtp()
                .equals(dto.getOtp())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid OTP");
        }

        return "Visitor Verified. Entry Allowed";
    }
}