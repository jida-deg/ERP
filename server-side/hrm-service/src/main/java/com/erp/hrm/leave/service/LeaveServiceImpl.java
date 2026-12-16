package com.erp.hrm.leave.service;

import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;
import com.erp.hrm.kafka.event.leave.LeaveApprovedEvent;
import com.erp.hrm.kafka.event.leave.LeaveCancelledEvent;
import com.erp.hrm.kafka.event.leave.LeaveRejectedEvent;
import com.erp.hrm.kafka.event.leave.LeaveRequestedEvent;
import com.erp.hrm.leave.dto.*;
import com.erp.hrm.leave.entity.*;
import com.erp.hrm.leave.mapper.LeaveMapper;
import com.erp.hrm.leave.producer.LeaveEventProducer;
import com.erp.hrm.leave.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveMapper leaveMapper;
    private final LeaveEventProducer leaveEventProducer;

    // ---------------------------------------------------------
    // CREATE LEAVE REQUEST
    // ---------------------------------------------------------

    @Override
    public LeaveRequestResponse createLeaveRequest(
            LeaveRequestCreateRequest request) {

        validateLeaveDates(request.startDate(), request.endDate());

        // Current implementation supports one calendar year per request.
        if (request.startDate().getYear() != request.endDate().getYear()) {
            throw new IllegalArgumentException(
                    "A leave request cannot span multiple calendar years."
            );
        }

        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found."));

        LeaveType leaveType = leaveTypeRepository.findById(request.leaveTypeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Leave type not found."));

        if (!Boolean.TRUE.equals(leaveType.getActive())) {
            throw new IllegalArgumentException(
                    "This leave type is currently inactive."
            );
        }

        // Prevent overlapping pending or approved leave requests.
        boolean overlappingRequest =
                leaveRequestRepository
                        .existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                request.employeeId(),
                                List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                                request.endDate(),
                                request.startDate()
                        );

        if (overlappingRequest) {
            throw new DuplicateResourceException(
                    "An overlapping leave request already exists."
            );
        }

        // Inclusive calendar-day calculation.
        // Replace with your organization's working-day calendar when available.
        BigDecimal totalDays = BigDecimal.valueOf(
                ChronoUnit.DAYS.between(
                        request.startDate(),
                        request.endDate()
                ) + 1
        );

        LeaveRequest leaveRequest = new LeaveRequest();

        leaveRequest.setEmployee(employee);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setStartDate(request.startDate());
        leaveRequest.setEndDate(request.endDate());
        leaveRequest.setTotalDays(totalDays);
        leaveRequest.setReason(request.reason());
        leaveRequest.setStatus(LeaveStatus.PENDING);

        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);

        leaveEventProducer.publishLeaveRequested(new LeaveRequestedEvent(
                savedRequest.getId(),
                employee.getId(),
                employee.getEmployeeCode(),
                leaveType.getId(),
                leaveType.getName(),
                savedRequest.getStartDate(),
                savedRequest.getEndDate(),
                LocalDateTime.now()
        ));

        return leaveMapper.toRequestResponse(savedRequest);
    }

    // ---------------------------------------------------------
    // GET LEAVE REQUEST BY ID
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public LeaveRequestResponse getLeaveRequestById(UUID id) {

        LeaveRequest leaveRequest = findLeaveRequestById(id);

        return leaveMapper.toRequestResponse(leaveRequest);
    }

    // ---------------------------------------------------------
    // GET ALL LEAVE REQUESTS WITH FILTERS
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveRequestResponse> getAllLeaveRequests(
            LeaveSearchCriteria criteria,
            Pageable pageable) {

        Specification<LeaveRequest> specification =
                (root, query, cb) -> cb.conjunction();

        if (criteria != null) {

            if (criteria.employeeId() != null) {
                specification = specification.and(
                        (root, query, cb) ->
                                cb.equal(
                                        root.get("employee").get("id"),
                                        criteria.employeeId()
                                )
                );
            }

            if (criteria.leaveTypeId() != null) {
                specification = specification.and(
                        (root, query, cb) ->
                                cb.equal(
                                        root.get("leaveType").get("id"),
                                        criteria.leaveTypeId()
                                )
                );
            }

            if (criteria.status() != null) {
                specification = specification.and(
                        (root, query, cb) ->
                                cb.equal(
                                        root.get("status"),
                                        criteria.status()
                                )
                );
            }

            if (criteria.startDate() != null) {
                specification = specification.and(
                        (root, query, cb) ->
                                cb.greaterThanOrEqualTo(
                                        root.get("startDate"),
                                        criteria.startDate()
                                )
                );
            }

            if (criteria.endDate() != null) {
                specification = specification.and(
                        (root, query, cb) ->
                                cb.lessThanOrEqualTo(
                                        root.get("endDate"),
                                        criteria.endDate()
                                )
                );
            }
        }

        return leaveRequestRepository
                .findAll(specification, pageable)
                .map(leaveMapper::toRequestResponse);
    }

    // ---------------------------------------------------------
    // GET EMPLOYEE LEAVE REQUESTS
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getEmployeeLeaveRequests(UUID employeeId) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found.");
        }

        return leaveRequestRepository
                .findByEmployeeId(employeeId)
                .stream()
                .map(leaveMapper::toRequestResponse)
                .toList();
    }

    // ---------------------------------------------------------
    // APPROVE OR REJECT LEAVE REQUEST
    // ---------------------------------------------------------

    @Override
    public LeaveRequestResponse approveOrRejectLeaveRequest(
            UUID requestId,
            LeaveApprovalRequest request,
            UUID approverId) {

        LeaveRequest leaveRequest = findLeaveRequestById(requestId);

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending leave requests can be reviewed."
            );
        }

        if (Boolean.TRUE.equals(request.approved())) {

            approveLeave(leaveRequest, approverId);

        } else {

            rejectLeave(leaveRequest, request, approverId);
        }

        LeaveRequest savedRequest =
                leaveRequestRepository.save(leaveRequest);

        if (savedRequest.getStatus() == LeaveStatus.APPROVED) {
            leaveEventProducer.publishLeaveApproved(new LeaveApprovedEvent(
                    savedRequest.getId(),
                    savedRequest.getEmployee().getId(),
                    savedRequest.getLeaveType().getId(),
                    savedRequest.getStartDate(),
                    savedRequest.getEndDate(),
                    savedRequest.getApprovedBy(),
                    savedRequest.getApprovedAt()
            ));
        } else {
            leaveEventProducer.publishLeaveRejected(new LeaveRejectedEvent(
                    savedRequest.getId(),
                    savedRequest.getEmployee().getId(),
                    savedRequest.getApprovedBy(),
                    savedRequest.getRejectionReason(),
                    savedRequest.getApprovedAt()
            ));
        }

        return leaveMapper.toRequestResponse(savedRequest);
    }

    private void approveLeave(
            LeaveRequest leaveRequest,
            UUID approverId) {

        LeaveType leaveType = leaveRequest.getLeaveType();

        // Deduct balance only for paid leave.
        if (Boolean.TRUE.equals(leaveType.getPaid())) {

            int year = leaveRequest.getStartDate().getYear();

            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeIdAndLeaveTypeIdAndYear(
                            leaveRequest.getEmployee().getId(),
                            leaveType.getId(),
                            year
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Leave balance not found for this employee."
                            )
                    );

            BigDecimal requestedDays = leaveRequest.getTotalDays();

            if (balance.getRemainingDays().compareTo(requestedDays) < 0) {
                throw new IllegalArgumentException(
                        "Insufficient leave balance."
                );
            }

            balance.setUsedDays(
                    balance.getUsedDays().add(requestedDays)
            );

            balance.setRemainingDays(
                    balance.getRemainingDays().subtract(requestedDays)
            );

            leaveBalanceRepository.save(balance);
        }

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setApprovedBy(approverId);
        leaveRequest.setApprovedAt(LocalDateTime.now());
    }

    private void rejectLeave(
            LeaveRequest leaveRequest,
            LeaveApprovalRequest request,
            UUID approverId) {

        if (request.rejectionReason() == null ||
                request.rejectionReason().isBlank()) {

            throw new IllegalArgumentException(
                    "A rejection reason is required."
            );
        }

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequest.setApprovedBy(approverId);
        leaveRequest.setApprovedAt(LocalDateTime.now());
        leaveRequest.setRejectionReason(request.rejectionReason());
    }

    // ---------------------------------------------------------
    // CANCEL LEAVE REQUEST
    // ---------------------------------------------------------

    @Override
    public void cancelLeaveRequest(UUID requestId) {
        cancelLeaveRequest(requestId, null);
    }

    @Override
    public void cancelEmployeeLeaveRequest(UUID requestId, UUID employeeId) {
        cancelLeaveRequest(requestId, employeeId);
    }

    private void cancelLeaveRequest(UUID requestId, UUID employeeId) {

        LeaveRequest leaveRequest = findLeaveRequestById(requestId);

        if (employeeId != null &&
                !employeeId.equals(leaveRequest.getEmployee().getId())) {
            throw new ResourceNotFoundException("Leave request not found.");
        }

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending leave requests can be cancelled."
            );
        }

        leaveRequest.setStatus(LeaveStatus.CANCELLED);

        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);

        leaveEventProducer.publishLeaveCancelled(new LeaveCancelledEvent(
                savedRequest.getId(),
                savedRequest.getEmployee().getId(),
                LocalDateTime.now()
        ));
    }

    // ---------------------------------------------------------
    // GET EMPLOYEE LEAVE BALANCES
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<LeaveBalanceResponse> getEmployeeLeaveBalances(
            UUID employeeId,
            Integer year) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found.");
        }

        int selectedYear = year != null
                ? year
                : Year.now().getValue();

        return leaveBalanceRepository
                .findByEmployeeIdAndYear(employeeId, selectedYear)
                .stream()
                .map(leaveMapper::toBalanceResponse)
                .toList();
    }

    // ---------------------------------------------------------
    // CREATE LEAVE TYPE
    // ---------------------------------------------------------

    @Override
    public LeaveTypeResponse createLeaveType(LeaveTypeRequest request) {

        if (leaveTypeRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException(
                    "A leave type with this code already exists."
            );
        }

        LeaveType leaveType = leaveMapper.toLeaveTypeEntity(request);

        LeaveType savedLeaveType =
                leaveTypeRepository.save(leaveType);

        return leaveMapper.toLeaveTypeResponse(savedLeaveType);
    }

    // ---------------------------------------------------------
    // GET ALL LEAVE TYPES
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<LeaveTypeResponse> getAllLeaveTypes() {

        return leaveTypeRepository
                .findAll()
                .stream()
                .map(leaveMapper::toLeaveTypeResponse)
                .toList();
    }

    // ---------------------------------------------------------
    // PRIVATE HELPER METHODS
    // ---------------------------------------------------------

    private LeaveRequest findLeaveRequestById(UUID id) {

        return leaveRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Leave request not found."
                        )
                );
    }

    private void validateLeaveDates(
            LocalDate startDate,
            LocalDate endDate) {

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Leave cannot be requested for a past date."
            );
        }
    }
}