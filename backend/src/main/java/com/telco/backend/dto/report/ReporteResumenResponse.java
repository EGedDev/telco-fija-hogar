package com.telco.backend.dto.report;

import java.math.BigDecimal;
import java.util.List;

public class ReporteResumenResponse {

    private long pendientes;
    private long aprobadas;
    private long rechazadas;
    private BigDecimal montoTotalAprobadas;
    private List<VentaPorDiaResponse> ventasPorDia;

    public ReporteResumenResponse(
            long pendientes,
            long aprobadas,
            long rechazadas,
            BigDecimal montoTotalAprobadas,
            List<VentaPorDiaResponse> ventasPorDia
    ) {
        this.pendientes = pendientes;
        this.aprobadas = aprobadas;
        this.rechazadas = rechazadas;
        this.montoTotalAprobadas = montoTotalAprobadas;
        this.ventasPorDia = ventasPorDia;
    }

    public long getPendientes() {
        return pendientes;
    }

    public long getAprobadas() {
        return aprobadas;
    }

    public long getRechazadas() {
        return rechazadas;
    }

    public BigDecimal getMontoTotalAprobadas() {
        return montoTotalAprobadas;
    }

    public List<VentaPorDiaResponse> getVentasPorDia() {
        return ventasPorDia;
    }
}