package com.erp.hrm.leave.entity;

import com.erp.hrm.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "leave_types")
@Getter
@Setter
public class LeaveType extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "default_days", nullable = false)
    private Integer defaultDays;

    @Column(nullable = false)
    private Boolean paid = true;

    @Column(nullable = false)
    private Boolean active = true;
}