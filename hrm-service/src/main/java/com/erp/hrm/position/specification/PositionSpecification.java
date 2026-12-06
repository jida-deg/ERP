package com.erp.hrm.position.specification;

import com.erp.hrm.position.dto.PositionSearchCriteria;
import com.erp.hrm.position.entity.Position;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class PositionSpecification {

    private PositionSpecification() {
    }

    public static Specification<Position> withFilters(PositionSearchCriteria criteria) {
        Specification<Position> specification =
                (root, query, cb) -> cb.conjunction();

        if (criteria.positionCode() != null && !criteria.positionCode().isBlank()) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("positionCode"), criteria.positionCode())
            );
        }

        if (criteria.title() != null && !criteria.title().isBlank()) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.like(
                                    cb.lower(root.get("title")),
                                    "%" + criteria.title().toLowerCase(Locale.ROOT) + "%"
                            )
            );
        }

        if (criteria.departmentId() != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("department").get("id"), criteria.departmentId())
            );
        }

        if (criteria.status() != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("status"), criteria.status())
            );
        }

        return specification;
    }
}
