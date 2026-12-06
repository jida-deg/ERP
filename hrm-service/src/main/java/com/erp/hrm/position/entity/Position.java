package com.erp.hrm.position.entity;

import com.erp.hrm.department.entity.Department;
import com.erp.hrm.util.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "positions")
public class Position extends BaseEntity {

    @Column(name = "position_code", nullable = false, length = 30, unique = true)
    private String positionCode;

    @Column(name = "name", nullable = false, length = 100)
    private String title;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PositionStatus status = PositionStatus.ACTIVE;

    // Getters and Setters
    public String getPositionCode() {
        return positionCode;
    }

    public void setPositionCode(String positionCode) {
        this.positionCode = positionCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public PositionStatus getStatus() {
        return status;
    }

    public void setStatus(PositionStatus status) {
        this.status = status;
    }
}
