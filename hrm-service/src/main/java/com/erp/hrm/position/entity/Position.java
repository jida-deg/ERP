package com.erp.hrm.position.entity;
import com.erp.hrm.util.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "positions")
public class Position extends BaseEntity {

    @Column(name = "position_code", nullable = false, length = 30, unique = true)
    private String positionCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PositionStatus getStatus() {
        return status;
    }

    public void setStatus(PositionStatus status) {
        this.status = status;
    }
}
