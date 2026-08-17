package com.telco.backend.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public class VentaPorDiaResponse {

    private LocalDate fecha;
    private long count;
    private BigDecimal monto;

    public VentaPorDiaResponse(
            LocalDate fecha,
            long count,
            BigDecimal monto
    ) {
        this.fecha = fecha;
        this.count = count;
        this.monto = monto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public long getCount() {
        return count;
    }

    public BigDecimal getMonto() {
        return monto;
    }
}