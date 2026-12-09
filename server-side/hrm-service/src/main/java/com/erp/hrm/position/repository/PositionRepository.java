package com.erp.hrm.position.repository;

import com.erp.hrm.position.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

import java.util.UUID;

public interface PositionRepository extends JpaRepository<Position, UUID>,
        JpaSpecificationExecutor<Position> {
    // Additional query methods can be defined here if needed
    // Position findByPositionCode(String positionCode);

     Optional<Position> findByPositionCode(String positionCode);

     boolean existsByPositionCode(String positionCode);

     boolean existsByTitleIgnoreCase(String title);

    
    
}
