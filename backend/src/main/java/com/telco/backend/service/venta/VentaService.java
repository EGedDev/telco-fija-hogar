package com.telco.backend.service.venta;

import com.telco.backend.dto.venta.VentaCreateRequest;
import com.telco.backend.dto.venta.VentaResponse;
import com.telco.backend.entity.Usuario;
import com.telco.backend.entity.Venta;
import com.telco.backend.enums.EstadoVenta;
import com.telco.backend.repository.VentaRepository;
import com.telco.backend.specification.VentaSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;

    public VentaService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    @Transactional
    public Venta crearVenta(VentaCreateRequest request, Usuario agente) {

        if (ventaRepository.existsByCodigoLlamada(request.getCodigoLlamada())) {
            throw new IllegalArgumentException(
                    "El codigo de llamada ya está registrado"
            );
        }

        Venta venta = new Venta(
                agente,
                request.getDniCliente(),
                request.getNombreCliente(),
                request.getTelefonoCliente(),
                request.getDireccionCliente(),
                request.getPlanActual(),
                request.getPlanNuevo(),
                request.getCodigoLlamada(),
                request.getProducto(),
                request.getMonto()
        );

        return ventaRepository.save(venta);
    }

    @Transactional(readOnly = true)
    public Page<VentaResponse> listarMisVentas(
            Usuario agente,
            EstadoVenta estado,
            LocalDateTime desde,
            LocalDateTime hasta,
            Pageable pageable
    ) {

        Specification<Venta> specification =
                VentaSpecifications.porAgenteId(agente.getId());

        if (estado != null) {
            specification = specification.and(
                    VentaSpecifications.porEstado(estado)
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
                .findAll(specification, pageable)
                .map(VentaResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<VentaResponse> listarPendientes(Pageable pageable) {

        Specification<Venta> specification =
                VentaSpecifications.porEstado(EstadoVenta.PENDIENTE);

        return ventaRepository
                .findAll(specification, pageable)
                .map(VentaResponse::fromEntity);
    }

    @Transactional
    public Venta aprobarVenta(Long ventaId) {

        Venta venta = obtenerVenta(ventaId);

        validarPendiente(venta);

        venta.setEstado(EstadoVenta.APROBADA);
        venta.setMotivoRechazo(null);
        venta.setFechaValidacion(LocalDateTime.now());

        return ventaRepository.save(venta);
    }

    @Transactional
    public Venta rechazarVenta(
            Long ventaId,
            String motivoRechazo
    ) {

        Venta venta = obtenerVenta(ventaId);

        validarPendiente(venta);

        if (motivoRechazo == null || motivoRechazo.isBlank()) {
            throw new IllegalArgumentException(
                    "El motivo de rechazo es obligatorio"
            );
        }

        venta.setEstado(EstadoVenta.RECHAZADA);
        venta.setMotivoRechazo(motivoRechazo.trim());
        venta.setFechaValidacion(LocalDateTime.now());

        return ventaRepository.save(venta);
    }

    private Venta obtenerVenta(Long ventaId) {

        return ventaRepository.findById(ventaId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Venta no encontrada"
                        )
                );
    }

    private void validarPendiente(Venta venta) {

        if (venta.getEstado() != EstadoVenta.PENDIENTE) {
            throw new IllegalStateException(
                    "Solo se puede procesar una venta PENDIENTE"
            );
        }
    }
}