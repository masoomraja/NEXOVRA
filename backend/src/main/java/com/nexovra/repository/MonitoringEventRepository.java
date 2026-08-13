package com.nexovra.repository;

import com.nexovra.entity.MonitoringEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoringEventRepository extends JpaRepository<MonitoringEvent, Long> {
    java.util.Optional<MonitoringEvent> findFirstByOrderByTimestampDesc();
}