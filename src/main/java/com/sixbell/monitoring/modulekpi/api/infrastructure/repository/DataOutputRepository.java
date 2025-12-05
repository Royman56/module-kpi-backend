package com.sixbell.monitoring.modulekpi.api.infrastructure.repository;

import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DataOutputRepository extends JpaRepository<DataOutput, Long> {
    Optional<DataOutput> findFirstByOrderByIdAsc();
}