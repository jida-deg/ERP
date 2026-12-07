package com.erp.hrm.employment.service;

import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;

import com.erp.hrm.employment.dto.*;
import com.erp.hrm.employment.entity.*;
import com.erp.hrm.employment.mapper.EmploymentMapper;
import com.erp.hrm.employment.producer.EmploymentEventProducer;
import com.erp.hrm.employment.repository.*;
import com.erp.hrm.kafka.event.employment.EmploymentContractActivatedEvent;
import com.erp.hrm.kafka.event.employment.EmploymentContractCreatedEvent;
import com.erp.hrm.kafka.event.employment.EmploymentContractRenewedEvent;
import com.erp.hrm.kafka.event.employment.EmploymentContractTerminatedEvent;
import com.erp.hrm.kafka.event.employment.EmploymentStatusChangedEvent;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.common.exception.DuplicateResourceException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmploymentServiceImpl implements EmploymentService {

    private final EmploymentContractRepository contractRepository;
    private final EmploymentHistoryRepository historyRepository;
    private final EmployeeRepository employeeRepository;
    private final EmploymentMapper employmentMapper;
    private final EmploymentEventProducer eventProducer;
    // ==========================================
    // CREATE CONTRACT
    // ==========================================

    @Override
    public EmploymentContractResponse createContract(
            EmploymentContractRequest request
    ) {

        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found: " + request.employeeId()
                ));

        if (contractRepository.existsByContractNumber(
                request.contractNumber())) {
            throw new DuplicateResourceException(
                    "Contract number already exists: " +
                            request.contractNumber()
            );
        }

        validateContractDates(request);

        EmploymentContract contract =
                employmentMapper.toContractEntity(request, employee);

        contract.setStatus(ContractStatus.DRAFT);

        EmploymentContract savedContract =
                contractRepository.save(contract);

        saveHistory(
                employee,
                savedContract,
                EmploymentChangeType.CONTRACT_CREATED,
                null,
                savedContract.getContractNumber(),
                savedContract.getStartDate(),
                "Employment contract created",
                null
        );

        EmploymentContractCreatedEvent event =
                new EmploymentContractCreatedEvent(
                        savedContract.getId(),
                        employee.getId(),
                        savedContract.getContractNumber(),
                        savedContract.getContractType().name(),
                        savedContract.getEmploymentType().name(),
                        savedContract.getStartDate(),
                        savedContract.getEndDate(),
                        LocalDateTime.now()
                );
        publishAfterCommit(
                () -> eventProducer.publishContractCreated(event)
        );

        log.info("Employment contract created: {}",
                savedContract.getContractNumber());

        return employmentMapper.toContractResponse(savedContract);
    }

    // ==========================================
    // UPDATE CONTRACT
    // ==========================================

    @Override
    public EmploymentContractResponse updateContract(
            UUID contractId,
            EmploymentContractRequest request
    ) {

        EmploymentContract contract = findContract(contractId);

        if (contract.getStatus() != ContractStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft contracts can be updated"
            );
        }

        if (!contract.getEmployee().getId().equals(request.employeeId())) {
            throw new IllegalArgumentException(
                    "Employee cannot be changed on an existing contract"
            );
        }

        contractRepository.findByContractNumber(request.contractNumber())
                .filter(existing -> !existing.getId().equals(contractId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Contract number already exists"
                    );
                });

        validateContractDates(request);

        employmentMapper.updateContract(contract, request);

        EmploymentContract updatedContract =
                contractRepository.save(contract);

        log.info("Employment contract updated: {}", contractId);

        return employmentMapper.toContractResponse(updatedContract);
    }

    // ==========================================
    // GET CONTRACT BY ID
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public EmploymentContractResponse getContractById(UUID contractId) {

        EmploymentContract contract = findContract(contractId);

        return employmentMapper.toContractResponse(contract);
    }

    // ==========================================
    // GET ALL CONTRACTS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public Page<EmploymentContractResponse> getAllContracts(
            EmploymentSearchCriteria criteria,
            Pageable pageable
    ) {

        return contractRepository.findAll(
                EmploymentSpecification.withFilters(criteria),
                pageable
        ).map(employmentMapper::toContractResponse);
    }

    // ==========================================
    // GET EMPLOYEE CONTRACTS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<EmploymentContractResponse> getEmployeeContracts(
            UUID employeeId
    ) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException(
                    "Employee not found: " + employeeId
            );
        }

        return contractRepository.findByEmployeeId(employeeId)
                .stream()
                .map(employmentMapper::toContractResponse)
                .toList();
    }

    // ==========================================
    // UPDATE CONTRACT STATUS
    // ==========================================

    @Override
    public EmploymentContractResponse updateContractStatus(
            UUID contractId,
            ContractStatus status,
            UUID changedBy
    ) {

        EmploymentContract contract = findContract(contractId);

        ContractStatus previousStatus = contract.getStatus();

        if (previousStatus == status) {
            return employmentMapper.toContractResponse(contract);
        }

        validateStatusTransition(previousStatus, status);

        contract.setStatus(status);

        EmploymentContract updatedContract =
                contractRepository.save(contract);

        saveHistory(
                contract.getEmployee(),
                contract,
                status == ContractStatus.TERMINATED
                        ? EmploymentChangeType.CONTRACT_TERMINATED
                        : status == ContractStatus.RENEWED
                        ? EmploymentChangeType.CONTRACT_RENEWED
                        : EmploymentChangeType.STATUS_CHANGED,
                previousStatus.name(),
                status.name(),
                LocalDate.now(),
                "Contract status changed",
                changedBy
        );

        publishStatusEvent(
                contract,
                previousStatus,
                status,
                changedBy
        );

        log.info("Contract {} status changed from {} to {}",
                contractId, previousStatus, status);

        return employmentMapper.toContractResponse(updatedContract);
    }

    // ==========================================
    // DELETE DRAFT CONTRACT
    // ==========================================

    @Override
    public void deleteDraftContract(UUID contractId) {

        EmploymentContract contract = findContract(contractId);

        if (contract.getStatus() != ContractStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft contracts can be deleted"
            );
        }

        contractRepository.delete(contract);

        log.info("Draft employment contract deleted: {}", contractId);
    }

    // ==========================================
    // GET EMPLOYEE EMPLOYMENT HISTORY
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<EmploymentHistoryResponse> getEmployeeEmploymentHistory(
            UUID employeeId
    ) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException(
                    "Employee not found: " + employeeId
            );
        }

        return historyRepository
                .findByEmployeeIdOrderByEffectiveDateDesc(employeeId)
                .stream()
                .map(employmentMapper::toHistoryResponse)
                .toList();
    }

    // ==========================================
    // GET CONTRACT EMPLOYMENT HISTORY
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<EmploymentHistoryResponse> getContractEmploymentHistory(
            UUID contractId
    ) {

        findContract(contractId);

        return historyRepository.findByContractId(contractId)
                .stream()
                .map(employmentMapper::toHistoryResponse)
                .toList();
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private EmploymentContract findContract(UUID contractId) {

        return contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employment contract not found: " + contractId
                ));
    }

    private void validateContractDates(
            EmploymentContractRequest request
    ) {

        if (request.endDate() != null &&
                request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "Contract end date cannot be before start date"
            );
        }

        if (request.probationEndDate() != null &&
                request.probationStartDate() == null) {
            throw new IllegalArgumentException(
                    "Probation start date is required when an end date is provided"
            );
        }

        if (request.probationStartDate() != null &&
                request.probationEndDate() != null &&
                request.probationEndDate()
                        .isBefore(request.probationStartDate())) {
            throw new IllegalArgumentException(
                    "Probation end date cannot be before probation start date"
            );
        }

        if (request.probationStartDate() != null &&
                request.probationStartDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "Probation cannot start before the contract"
            );
        }

        if (request.endDate() != null &&
                request.probationEndDate() != null &&
                request.probationEndDate().isAfter(request.endDate())) {
            throw new IllegalArgumentException(
                    "Probation cannot end after the contract"
            );
        }
    }

    private void validateStatusTransition(
            ContractStatus current,
            ContractStatus next
    ) {

        boolean valid = switch (current) {
            case DRAFT ->
                    next == ContractStatus.ACTIVE;

            case ACTIVE ->
                    next == ContractStatus.EXPIRED ||
                    next == ContractStatus.TERMINATED ||
                    next == ContractStatus.RENEWED;

            case EXPIRED, TERMINATED, RENEWED -> false;
        };

        if (!valid) {
            throw new IllegalStateException(
                    "Invalid contract status transition: " +
                            current + " -> " + next
            );
        }
    }

    private void saveHistory(
            Employee employee,
            EmploymentContract contract,
            EmploymentChangeType changeType,
            String previousValue,
            String newValue,
            LocalDate effectiveDate,
            String reason,
            UUID changedBy
    ) {

        EmploymentHistory history = EmploymentHistory.builder()
                .employee(employee)
                .contract(contract)
                .changeType(changeType)
                .previousValue(previousValue)
                .newValue(newValue)
                .effectiveDate(effectiveDate)
                .reason(reason)
                .changedBy(changedBy)
                .build();

        historyRepository.save(history);
    }

    private void publishStatusEvent(
            EmploymentContract contract,
            ContractStatus previousStatus,
            ContractStatus status,
            UUID changedBy
    ) {
        UUID contractId = contract.getId();
        UUID employeeId = contract.getEmployee().getId();
        String contractNumber = contract.getContractNumber();
        LocalDateTime occurredAt = LocalDateTime.now();

        switch (status) {
            case ACTIVE -> {
                EmploymentContractActivatedEvent event =
                        new EmploymentContractActivatedEvent(
                                contractId,
                                employeeId,
                                contractNumber,
                                changedBy,
                                occurredAt
                        );
                publishAfterCommit(
                        () -> eventProducer.publishContractActivated(event)
                );
            }
            case TERMINATED -> {
                EmploymentContractTerminatedEvent event =
                        new EmploymentContractTerminatedEvent(
                                contractId,
                                employeeId,
                                contractNumber,
                                changedBy,
                                occurredAt
                        );
                publishAfterCommit(
                        () -> eventProducer.publishContractTerminated(event)
                );
            }
            case RENEWED -> {
                EmploymentContractRenewedEvent event =
                        new EmploymentContractRenewedEvent(
                                contractId,
                                employeeId,
                                contractNumber,
                                changedBy,
                                occurredAt
                        );
                publishAfterCommit(
                        () -> eventProducer.publishContractRenewed(event)
                );
            }
            case EXPIRED, DRAFT -> {
                EmploymentStatusChangedEvent event =
                        new EmploymentStatusChangedEvent(
                                contractId,
                                employeeId,
                                previousStatus.name(),
                                status.name(),
                                changedBy,
                                occurredAt
                        );
                publishAfterCommit(
                        () -> eventProducer.publishStatusChanged(event)
                );
            }
        }
    }

    private void publishAfterCommit(Runnable publisher) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        publisher.run();
                    }
                }
        );
    }
}