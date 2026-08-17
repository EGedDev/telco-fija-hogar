package com.telco.backend.service.supervisor;

import com.telco.backend.dto.venta.VentaResponse;
import com.telco.backend.entity.Usuario;
import com.telco.backend.entity.Venta;
import com.telco.backend.enums.EstadoVenta;
import com.telco.backend.repository.VentaRepository;
import com.telco.backend.specification.VentaSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SupervisorService {

    private final VentaRepository ventaRepository;

    public SupervisorService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listarVentasEquipo(
            Usuario supervisor,
            EstadoVenta estado,
            Long agenteId,
            LocalDateTime desde,
            LocalDateTime hasta
    ) {

        Specification<Venta> specification =
                VentaSpecifications.porSupervisorId(
                        supervisor.getId()
                );

        if (estado != null) {
            specification = specification.and(
                    VentaSpecifications.porEstado(estado)
            );
        }

        if (agenteId != null) {
            specification = specification.and(
                    VentaSpecifications.porAgenteId(agenteId)
            );
        }

        if (desde != null) {
            specification = specification.and(
                    VentaSpecifications.desde(desde)
            );
        }

        if (hasta != null) {
            specification = specification.and(
                    VentaSpecifications.hasta(hasta)
            );
        }

        return ventaRepository
                .findAll(
                        specification,
                        Sort.by(
                                Sort.Direction.DESC,
                                "fechaRegistro"
                        )
                )
                .stream()
                .map(VentaResponse::fromEntity)
                .toList();
    }
}