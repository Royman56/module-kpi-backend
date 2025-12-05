package com.sixbell.monitoring.modulekpi.api.infrastructure.repository;

import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FTPServerRepository extends JpaRepository<FTPServer, Long> {
    Optional<FTPServer> findFirstByOrderByIdAsc();
}
