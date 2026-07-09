package com.society.societybackend.visitor.specification;

import com.society.societybackend.visitor.entity.VisitorRequest;
import com.society.societybackend.visitor.entity.VisitorStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class VisitorSpecification {

    public static Specification<VisitorRequest> hasFlatNo(String flatNo) {

        return (root, query, cb) -> {

            if (flatNo == null || flatNo.isBlank()) {
                return cb.conjunction();
            }

            return cb.equal(root.get("flatNo"), flatNo);
        };
    }

    public static Specification<VisitorRequest> hasDate(LocalDate date) {

        return (root, query, cb) -> {

            LocalDate filterDate = (date == null)
                    ? LocalDate.now()
                    : date;

            LocalDateTime start = filterDate.atStartOfDay();
            LocalDateTime end = filterDate.plusDays(1).atStartOfDay();

            return cb.between(
                    root.get("createdAt"),
                    start,
                    end
            );
        };
    }


    public static Specification<VisitorRequest> hasVisitorName(
            String visitorName) {

        return (root, query, cb) -> {

            if (visitorName == null || visitorName.isBlank()) {
                return cb.conjunction();
            }

            return cb.like(
                    cb.lower(root.get("visitorName")),
                    "%" + visitorName.toLowerCase() + "%"
            );
        };
    }

    public static Specification<VisitorRequest> hasStatus(
            VisitorStatus status) {

        return (root, query, cb) -> {

            if (status == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("status"),
                    status
            );
        };
    }
}