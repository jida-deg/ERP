package com.erp.hrm.position.repository;

import com.erp.hrm.position.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PositionRepository extends JpaRepository<Position, UUID> {
    // Additional query methods can be defined here if needed
    Position findByPositionCode(String positionCode);
    
    
}
