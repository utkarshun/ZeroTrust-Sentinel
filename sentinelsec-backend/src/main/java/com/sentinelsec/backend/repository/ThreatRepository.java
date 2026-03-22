package com.sentinelsec.backend.repository;

import com.sentinelsec.backend.model.ThreatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ThreatRepository extends JpaRepository<ThreatEntity,Long> {
}
