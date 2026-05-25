package com.banco.clientes.repository;


import com.banco.clientes.domain.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Buscar por identificación (cédula)
    Optional<Cliente> findByIdentificacion(String identificacion);

    // Verificar si ya existe un cliente con esa identificación
    boolean existsByIdentificacion(String identificacion);
}