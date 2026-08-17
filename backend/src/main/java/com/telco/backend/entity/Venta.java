package com.telco.backend.entity;

import com.telco.backend.enums.EstadoVenta;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "ventas",
        indexes = {
                @Index(name = "idx_venta_agente_id", columnList = "agente_id"),
                @Index(name = "idx_venta_estado", columnList = "estado"),
                @Index(name = "idx_venta_fecha_registro", columnList = "fecha_registro")
        }
)
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "agente_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_venta_agente")
    )
    private Usuario agente;

    @Column(name = "dni_cliente", nullable = false, length = 11)
    private String dniCliente;

    @Column(name = "nombre_cliente", nullable = false, length = 150)
    private String nombreCliente;

    @Column(name = "telefono_cliente", nullable = false, length = 9)
    private String telefonoCliente;

    @Column(name = "direccion_cliente", nullable = false, length = 200)
    private String direccionCliente;

    @Column(name = "plan_actual", nullable = false, length = 100)
    private String planActual;

    @Column(name = "plan_nuevo", nullable = false, length = 100)
    private String planNuevo;

    @Column(
            name = "codigo_llamada",
            nullable = false,
            unique = true,
            length = 50
    )
    private String codigoLlamada;

    @Column(nullable = false, length = 50)
    private String producto;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVenta estado;

    @Column(name = "motivo_rechazo", length = 500)
    private String motivoRechazo;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_validacion")
    private LocalDateTime fechaValidacion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Venta() {
        // Constructor requerido por JPA
    }

    public Venta(
            Usuario agente,
            String dniCliente,
            String nombreCliente,
            String telefonoCliente,
            String direccionCliente,
            String planActual,
            String planNuevo,
            String codigoLlamada,
            String producto,
            BigDecimal monto
    ) {
        LocalDateTime now = LocalDateTime.now();

        this.agente = agente;
        this.dniCliente = dniCliente;
        this.nombreCliente = nombreCliente;
        this.telefonoCliente = telefonoCliente;
        this.direccionCliente = direccionCliente;
        this.planActual = planActual;
        this.planNuevo = planNuevo;
        this.codigoLlamada = codigoLlamada;
        this.producto = producto;
        this.monto = monto;

        this.estado = EstadoVenta.PENDIENTE;
        this.fechaRegistro = now;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        if (this.estado == null) {
            this.estado = EstadoVenta.PENDIENTE;
        }

        if (this.fechaRegistro == null) {
            this.fechaRegistro = now;
        }

        if (this.createdAt == null) {
            this.createdAt = now;
        }

        if (this.updatedAt == null) {
            this.updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Usuario getAgente() {
        return agente;
    }

    public void setAgente(Usuario agente) {
        this.agente = agente;
    }

    public String getDniCliente() {
        return dniCliente;
    }

    public void setDniCliente(String dniCliente) {
        this.dniCliente = dniCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public String getDireccionCliente() {
        return direccionCliente;
    }

    public void setDireccionCliente(String direccionCliente) {
        this.direccionCliente = direccionCliente;
    }

    public String getPlanActual() {
        return planActual;
    }

    public void setPlanActual(String planActual) {
        this.planActual = planActual;
    }

    public String getPlanNuevo() {
        return planNuevo;
    }

    public void setPlanNuevo(String planNuevo) {
        this.planNuevo = planNuevo;
    }

    public String getCodigoLlamada() {
        return codigoLlamada;
    }

    public void setCodigoLlamada(String codigoLlamada) {
        this.codigoLlamada = codigoLlamada;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoVenta estado) {
        this.estado = estado;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public void setFechaValidacion(LocalDateTime fechaValidacion) {
        this.fechaValidacion = fechaValidacion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}