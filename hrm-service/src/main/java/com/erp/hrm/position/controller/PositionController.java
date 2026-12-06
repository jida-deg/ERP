package com.erp.hrm.position.controller;

import com.erp.hrm.position.dto.PositionRequest;
import com.erp.hrm.position.dto.PositionResponse;
import com.erp.hrm.position.dto.PositionSearchCriteria;
import com.erp.hrm.position.service.PositionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/positions")
@RequiredArgsConstructor
public class PositionController {

    private final PositionService positionService;

    // Create position
    @PostMapping
    public ResponseEntity<PositionResponse> createPosition(
            @Valid @RequestBody PositionRequest request) {

        PositionResponse response = positionService.createPosition(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get position by ID
    @GetMapping("/{id}")
    public ResponseEntity<PositionResponse> getPositionById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(positionService.getPositionById(id));
    }

    // Get all positions with search and pagination
    @GetMapping
    public ResponseEntity<Page<PositionResponse>> getAllPositions(
            @ModelAttribute PositionSearchCriteria criteria,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                positionService.getAllPositions(criteria, pageable)
        );
    }

    // Update position
    @PutMapping("/{id}")
    public ResponseEntity<PositionResponse> updatePosition(
            @PathVariable UUID id,
            @Valid @RequestBody PositionRequest request) {

        return ResponseEntity.ok(
                positionService.updatePosition(id, request)
        );
    }

    // Delete position
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePosition(
            @PathVariable UUID id) {

        positionService.deletePosition(id);

        return ResponseEntity.noContent().build();
    }
}