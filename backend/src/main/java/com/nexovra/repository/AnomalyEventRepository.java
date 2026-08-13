package com.nexovra.repository;

import com.nexovra.entity.AnomalyEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnomalyEventRepository extends JpaRepository<AnomalyEvent, Long> {
    long countByIsAnomaly(Boolean isAnomaly);
}