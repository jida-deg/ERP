package com.erp.hrm.payroll.service;

import com.erp.hrm.payroll.entity.PayrollRecord;
import com.erp.hrm.payroll.entity.PayrollStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class PayrollSpecification {

    private PayrollSpecification() {
    }

    public static Specification<PayrollRecord> withFilters(
            UUID employeeId,
            UUID payrollPeriodId,
            PayrollStatus status,
            String currency
    ) {
        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (employeeId != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("employee").get("id"),
                                employeeId
                        )
                );
            }

            if (payrollPeriodId != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("payrollPeriod").get("id"),
                                payrollPeriodId
                        )
                );
            }

            if (status != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("status"),
                                status
                        )
                );
            }

            if (currency != null && !currency.isBlank()) {
                predicates.add(
                        criteriaBuilder.equal(
                                criteriaBuilder.upper(root.get("currency")),
                                currency.trim().toUpperCase()
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}