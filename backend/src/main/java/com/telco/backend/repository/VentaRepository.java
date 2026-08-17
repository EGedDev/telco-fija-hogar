package com.telco.backend.repository;

import com.telco.backend.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VentaRepository
        extends JpaRepository<Venta, Long>, JpaSpecificationExecutor<Venta> {

    boolean existsByCodigoLlamada(String codigoLlamada);
}