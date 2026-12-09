package com.erp.hrm.attendance.specification;

import com.erp.hrm.attendance.dto.AttendanceSearchCriteria;
import com.erp.hrm.attendance.entity.Attendance;
import org.springframework.data.jpa.domain.Specification;

public final class AttendanceSpecification {

    private AttendanceSpecification() {
    }

    public static Specification<Attendance> withFilters(
            AttendanceSearchCriteria criteria) {
        Specification<Attendance> specification =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        if (criteria.employeeId() != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("employee").get("id"),
                                    criteria.employeeId()
                            )
            );
        }

        if (criteria.startDate() != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.greaterThanOrEqualTo(
                                    root.get("attendanceDate"),
                                    criteria.startDate()
                            )
            );
        }

        if (criteria.endDate() != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.lessThanOrEqualTo(
                                    root.get("attendanceDate"),
                                    criteria.endDate()
                            )
            );
        }

        if (criteria.status() != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("status"),
                                    criteria.status()
                            )
            );
        }

        return specification;
    }
}
