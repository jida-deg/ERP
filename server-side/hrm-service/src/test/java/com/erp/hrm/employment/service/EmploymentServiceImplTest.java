package com.erp.hrm.employment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;
import com.erp.hrm.employment.dto.EmploymentContractRequest;
import com.erp.hrm.employment.entity.ContractStatus;
import com.erp.hrm.employment.entity.ContractType;
import com.erp.hrm.employment.entity.EmploymentContract;
import com.erp.hrm.employment.entity.EmploymentType;
import com.erp.hrm.employment.mapper.EmploymentMapper;
import com.erp.hrm.employment.producer.EmploymentEventProducer;
import com.erp.hrm.employment.repository.EmploymentContractRepository;
import com.erp.hrm.employment.repository.EmploymentHistoryRepository;
import com.erp.hrm.kafka.event.employment.EmploymentContractCreatedEvent;
import com.erp.hrm.kafka.event.employment.EmploymentContractTerminatedEvent;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class EmploymentServiceImplTest {

    @Test
    void rejectsProbationEndDateWithoutStartDate() {
        EmploymentContractRepository contractRepository =
                mock(EmploymentContractRepository.class);
        EmploymentHistoryRepository historyRepository =
                mock(EmploymentHistoryRepository.class);
        EmployeeRepository employeeRepository =
                mock(EmployeeRepository.class);
        EmploymentMapper employmentMapper = mock(EmploymentMapper.class);
        EmploymentEventProducer eventProducer =
                mock(EmploymentEventProducer.class);
        EmploymentServiceImpl service = new EmploymentServiceImpl(
                contractRepository,
                historyRepository,
                employeeRepository,
                employmentMapper,
                eventProducer
        );

        UUID employeeId = UUID.randomUUID();
        Employee employee = mock(Employee.class);
        EmploymentContractRequest request = new EmploymentContractRequest(
                employeeId,
                "CON-001",
                ContractType.PERMANENT,
                EmploymentType.FULL_TIME,
                LocalDate.of(2026, 1, 1),
                null,
                null,
                LocalDate.of(2026, 3, 1),
                null,
                "ETB",
                null,
                null
        );

        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));
        when(contractRepository.existsByContractNumber("CON-001"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createContract(request)
        );

        verify(contractRepository, never()).save(any(EmploymentContract.class));
        verify(eventProducer, never())
                .publishContractCreated(any(EmploymentContractCreatedEvent.class));
    }

    @Test
    void publishesCreatedEventOnlyAfterTransactionCommit() {
        EmploymentContractRepository contractRepository =
                mock(EmploymentContractRepository.class);
        EmploymentHistoryRepository historyRepository =
                mock(EmploymentHistoryRepository.class);
        EmployeeRepository employeeRepository =
                mock(EmployeeRepository.class);
        EmploymentMapper employmentMapper = mock(EmploymentMapper.class);
        EmploymentEventProducer eventProducer =
                mock(EmploymentEventProducer.class);

        EmploymentServiceImpl service = new EmploymentServiceImpl(
                contractRepository,
                historyRepository,
                employeeRepository,
                employmentMapper,
                eventProducer
        );

        UUID employeeId = UUID.randomUUID();
        UUID contractId = UUID.randomUUID();
        Employee employee = mock(Employee.class);
        EmploymentContract contract = mock(EmploymentContract.class);
        EmploymentContractRequest request = new EmploymentContractRequest(
                employeeId,
                "CON-001",
                ContractType.PERMANENT,
                EmploymentType.FULL_TIME,
                LocalDate.of(2026, 1, 1),
                null,
                null,
                null,
                null,
                "ETB",
                null,
                null
        );

        when(employee.getId()).thenReturn(employeeId);
        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));
        when(contractRepository.existsByContractNumber("CON-001"))
                .thenReturn(false);
        when(employmentMapper.toContractEntity(request, employee))
                .thenReturn(contract);
        when(contractRepository.save(contract)).thenReturn(contract);
        when(contract.getId()).thenReturn(contractId);
        when(contract.getContractNumber()).thenReturn("CON-001");
        when(contract.getContractType()).thenReturn(ContractType.PERMANENT);
        when(contract.getEmploymentType()).thenReturn(EmploymentType.FULL_TIME);
        when(contract.getStartDate()).thenReturn(LocalDate.of(2026, 1, 1));

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.createContract(request);

            verify(eventProducer, never())
                    .publishContractCreated(any(EmploymentContractCreatedEvent.class));

            commitRegisteredCallbacks();

            ArgumentCaptor<EmploymentContractCreatedEvent> eventCaptor =
                    ArgumentCaptor.forClass(EmploymentContractCreatedEvent.class);
            verify(eventProducer).publishContractCreated(
                    eventCaptor.capture()
            );
            EmploymentContractCreatedEvent event = eventCaptor.getValue();
            assertEquals(contractId, event.contractId());
            assertEquals(employeeId, event.employeeId());
            assertEquals("CON-001", event.contractNumber());
            assertEquals("PERMANENT", event.contractType());
            assertEquals("FULL_TIME", event.employmentType());
            assertEquals(LocalDate.of(2026, 1, 1), event.startDate());
            assertNotNull(event.occurredAt());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void publishesTerminatedEventOnlyAfterTransactionCommit() {
        EmploymentContractRepository contractRepository =
                mock(EmploymentContractRepository.class);
        EmploymentHistoryRepository historyRepository =
                mock(EmploymentHistoryRepository.class);
        EmployeeRepository employeeRepository =
                mock(EmployeeRepository.class);
        EmploymentMapper employmentMapper = mock(EmploymentMapper.class);
        EmploymentEventProducer eventProducer =
                mock(EmploymentEventProducer.class);
        EmploymentServiceImpl service = new EmploymentServiceImpl(
                contractRepository,
                historyRepository,
                employeeRepository,
                employmentMapper,
                eventProducer
        );

        UUID contractId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();
        UUID changedBy = UUID.randomUUID();
        Employee employee = mock(Employee.class);
        EmploymentContract contract = mock(EmploymentContract.class);

        when(contractRepository.findById(contractId))
                .thenReturn(Optional.of(contract));
        when(contractRepository.save(contract)).thenReturn(contract);
        when(contract.getId()).thenReturn(contractId);
        when(contract.getEmployee()).thenReturn(employee);
        when(contract.getContractNumber()).thenReturn("CON-001");
        when(contract.getStatus()).thenReturn(ContractStatus.ACTIVE);
        when(employee.getId()).thenReturn(employeeId);

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.updateContractStatus(
                    contractId,
                    ContractStatus.TERMINATED,
                    changedBy
            );

            verify(eventProducer, never())
                    .publishContractTerminated(
                            any(EmploymentContractTerminatedEvent.class)
                    );

            commitRegisteredCallbacks();

            ArgumentCaptor<EmploymentContractTerminatedEvent> eventCaptor =
                    ArgumentCaptor.forClass(
                            EmploymentContractTerminatedEvent.class
                    );
            verify(eventProducer).publishContractTerminated(
                    eventCaptor.capture()
            );
            EmploymentContractTerminatedEvent event = eventCaptor.getValue();
            assertEquals(contractId, event.contractId());
            assertEquals(employeeId, event.employeeId());
            assertEquals("CON-001", event.contractNumber());
            assertEquals(changedBy, event.terminatedBy());
            assertNotNull(event.terminatedAt());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    private void commitRegisteredCallbacks() {
        for (TransactionSynchronization synchronization
                : TransactionSynchronizationManager.getSynchronizations()) {
            synchronization.afterCommit();
        }
    }
}
