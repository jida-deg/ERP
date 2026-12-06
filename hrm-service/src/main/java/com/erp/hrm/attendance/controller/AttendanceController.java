package com.erp.hrm.attendance.controller;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.attendance.dto.AttendanceCheckInRequest;
import com.erp.hrm.attendance.dto.AttendanceCheckOutRequest;
import com.erp.hrm.attendance.dto.AttendanceResponse;
import com.erp.hrm.attendance.dto.AttendanceSearchCriteria;
import com.erp.hrm.attendance.service.AttendanceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    // Employee check-in
    @PostMapping("/check-in")
    public ResponseEntity<AttendanceResponse> checkIn(
            @Valid @RequestBody AttendanceCheckInRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(attendanceService.checkIn(request));
    }

    // Employee check-out
    @PostMapping("/check-out")
    public ResponseEntity<AttendanceResponse> checkOut(
            @Valid @RequestBody AttendanceCheckOutRequest request) {

        return ResponseEntity.ok(
                attendanceService.checkOut(request)
        );
    }

    // Get attendance by ID
    @GetMapping("/{id}")
    public ResponseEntity<AttendanceResponse> getAttendanceById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Attendance not found with ID: " + id
                        ))
        );
    }

    // Get all attendance records with filters and pagination
    @GetMapping
    public ResponseEntity<Page<AttendanceResponse>> getAllAttendance(
            @ModelAttribute AttendanceSearchCriteria criteria,
            @PageableDefault(
                    size = 10,
                    sort = "attendanceDate",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                attendanceService.getAllAttendance(criteria, pageable)
        );
    }

    // Get attendance history for an employee
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<Page<AttendanceResponse>> getEmployeeAttendance(
            @PathVariable UUID employeeId,
            @PageableDefault(
                    size = 10,
                    sort = "attendanceDate",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                attendanceService.getEmployeeAttendance(employeeId, pageable)
        );
    }
}