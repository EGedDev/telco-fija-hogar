package com.telco.backend.dto.venta;

import com.telco.backend.entity.Venta;
import com.telco.backend.enums.EstadoVenta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VentaResponse {

    private Long id;
    private Long agenteId;
    private String dniCliente;
    private String nombreCliente;
    private String telefonoCliente;
    private String direccionCliente;
    private String planActual;
    private String planNuevo;
    private String codigoLlamada;
    private String producto;
    private BigDecimal monto;
    private EstadoVenta estado;
    private String motivoRechazo;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaValidacion;

    public VentaResponse(
            Long id,
            Long agenteId,
            String dniCliente,
            String nombreCliente,
            String telefonoCliente,
            String direccionCliente,
            String planActual,
            String planNuevo,
            String codigoLlamada,
            String producto,
            BigDecimal monto,
            EstadoVenta estado,
            String motivoRechazo,
            LocalDateTime fechaRegistro,
            LocalDateTime fechaValidacion
    ) {
        this.id = id;
        this.agenteId = agenteId;
        this.dniCliente = dniCliente;
        this.nombreCliente = nombreCliente;
        this.telefonoCliente = telefonoCliente;
        this.direccionCliente = direccionCliente;
        this.planActual = planActual;
        this.planNuevo = planNuevo;
        this.codigoLlamada = codigoLlamada;
        this.producto = producto;
        this.monto = monto;
        this.estado = estado;
        this.motivoRechazo = motivoRechazo;
        this.fechaRegistro = fechaRegistro;
        this.fechaValidacion = fechaValidacion;
    }

    public static VentaResponse fromEntity(Venta venta) {
        return new VentaResponse(
                venta.getId(),
                venta.getAgente().getId(),
                venta.getDniCliente(),
                venta.getNombreCliente(),
                venta.getTelefonoCliente(),
                venta.getDireccionCliente(),
                venta.getPlanActual(),
                venta.getPlanNuevo(),
                venta.getCodigoLlamada(),
                venta.getProducto(),
                venta.getMonto(),
                venta.getEstado(),
                venta.getMotivoRechazo(),
                venta.getFechaRegistro(),
                venta.getFechaValidacion()
        );
    }

    public Long getId() {
        return id;
    }

    public Long getAgenteId() {
        return agenteId;
    }

    public String getDniCliente() {
        return dniCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public String getDireccionCliente() {
        return direccionCliente;
    }

    public String getPlanActual() {
        return planActual;
    }

    public String getPlanNuevo() {
        return planNuevo;
    }

    public String getCodigoLlamada() {
        return codigoLlamada;
    }

    public String getProducto() {
        return producto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }
}