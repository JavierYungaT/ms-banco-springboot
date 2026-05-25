package com.banco.cuentas.repository;

import com.banco.cuentas.domain.entity.ClienteSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteSnapshotRepository extends JpaRepository<ClienteSnapshot, Long> {
}