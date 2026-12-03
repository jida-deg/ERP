package com.erp.hrm.employee.dto;

import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.entity.EmploymentType;

import java.time.LocalDate;
import java.util.UUID;

public class EmployeeSearchCriteria {

    private String employeeCode;

    private String firstName;

    private String lastName;

    private String email;

    private EmploymentStatus employmentStatus;

    private EmploymentType employmentType;

    private UUID departmentId;

    private UUID positionId;

    private LocalDate hireDateFrom;

    private LocalDate hireDateTo;

    public EmployeeSearchCriteria() {
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public EmploymentStatus getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(EmploymentStatus employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public EmploymentType getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }

    public UUID getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(UUID departmentId) {
        this.departmentId = departmentId;
    }

    public UUID getPositionId() {
        return positionId;
    }

    public void setPositionId(UUID positionId) {
        this.positionId = positionId;
    }

    public LocalDate getHireDateFrom() {
        return hireDateFrom;
    }

    public void setHireDateFrom(LocalDate hireDateFrom) {
        this.hireDateFrom = hireDateFrom;
    }

    public LocalDate getHireDateTo() {
        return hireDateTo;
    }

    public void setHireDateTo(LocalDate hireDateTo) {
        this.hireDateTo = hireDateTo;
    }
}