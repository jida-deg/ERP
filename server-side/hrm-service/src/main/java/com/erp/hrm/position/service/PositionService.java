package com.erp.hrm.position.service;

import com.erp.hrm.position.dto.PositionRequest;
import com.erp.hrm.position.dto.PositionResponse;
import com.erp.hrm.position.dto.PositionSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PositionService {

    PositionResponse createPosition(PositionRequest request);

    PositionResponse getPositionById(UUID id);

    Page<PositionResponse> getAllPositions(
            PositionSearchCriteria criteria,
            Pageable pageable
    );

    PositionResponse updatePosition(UUID id, PositionRequest request);

    void deletePosition(UUID id);
}