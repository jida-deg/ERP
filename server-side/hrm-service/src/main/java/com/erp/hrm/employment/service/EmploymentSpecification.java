package com.erp.hrm.employment.service;

import com.erp.hrm.employment.dto.EmploymentSearchCriteria;
import com.erp.hrm.employment.entity.EmploymentContract;

import org.springframework.data.jpa.domain.Specification;

public class EmploymentSpecification {

    private EmploymentSpecification() {}

    public static Specification<EmploymentContract> withFilters(
            EmploymentSearchCriteria criteria
    ) {

        return (root, query, cb) -> {

            var predicates = cb.conjunction();

            if (criteria == null) {
                return predicates;
            }

            if (criteria.employeeId() != null) {
                predicates = cb.and(
                        predicates,
                        cb.equal(
                                root.get("employee").get("id"),
                                criteria.employeeId()
                        )
                );
            }

            if (criteria.status() != null) {
                predicates = cb.and(
                        predicates,
                        cb.equal(root.get("status"), criteria.status())
                );
            }

            if (criteria.contractType() != null) {
                predicates = cb.and(
                        predicates,
                        cb.equal(
                                root.get("contractType"),
                                criteria.contractType()
                        )
                );
            }

            if (criteria.employmentType() != null) {
                predicates = cb.and(
                        predicates,
                        cb.equal(
                                root.get("employmentType"),
                                criteria.employmentType()
                        )
                );
            }

            if (criteria.startDate() != null) {
                predicates = cb.and(
                        predicates,
                        cb.greaterThanOrEqualTo(
                                root.get("startDate"),
                                criteria.startDate()
                        )
                );
            }

            if (criteria.endDate() != null) {
                predicates = cb.and(
                        predicates,
                        cb.lessThanOrEqualTo(
                                root.get("startDate"),
                                criteria.endDate()
                        )
                );
            }

            return predicates;
        };
    }
}