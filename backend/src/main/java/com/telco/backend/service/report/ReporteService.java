package com.telco.backend.service.report;

import com.telco.backend.dto.report.ReporteResumenResponse;
import com.telco.backend.dto.report.VentaPorDiaResponse;
import com.telco.backend.entity.Usuario;
import com.telco.backend.entity.Venta;
import com.telco.backend.enums.EstadoVenta;
import com.telco.backend.repository.VentaRepository;
import com.telco.backend.specification.VentaSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReporteService {

    private final VentaRepository ventaRepository;

    public ReporteService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    @Transactional(readOnly = true)
    public ReporteResumenResponse generarResumen(
            Usuario supervisor,
            LocalDateTime desde,
            LocalDateTime hasta
    ) {

        Specification<Venta> specification =
                VentaSpecifications.porSupervisorId(
                        supervisor.getId()
                );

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

        List<Venta> ventas = ventaRepository.findAll(specification);

        Map<EstadoVenta, Long> conteos = new EnumMap<>(
                EstadoVenta.class
        );

        for (EstadoVenta estado : EstadoVenta.values()) {
            conteos.put(estado, 0L);
        }

        ventas.forEach(venta ->
                conteos.merge(
                        venta.getEstado(),
                        1L,
                        Long::sum
                )
        );

        BigDecimal montoTotalAprobadas =
                ventas.stream()
                        .filter(venta ->
                                venta.getEstado() ==
                                        EstadoVenta.APROBADA
                        )
                        .map(Venta::getMonto)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        List<VentaPorDiaResponse> ventasPorDia =
                ventas.stream()
                        .collect(
                                Collectors.groupingBy(
                                        venta ->
                                                venta.getFechaRegistro()
                                                        .toLocalDate()
                                )
                        )
                        .entrySet()
                        .stream()
                        .map(entry -> {

                            LocalDate fecha = entry.getKey();

                            List<Venta> ventasDelDia =
                                    entry.getValue();

                            BigDecimal monto =
                                    ventasDelDia.stream()
                                            .map(Venta::getMonto)
                                            .reduce(
                                                    BigDecimal.ZERO,
                                                    BigDecimal::add
                                            );

                            return new VentaPorDiaResponse(
                                    fecha,
                                    ventasDelDia.size(),
                                    monto
                            );
                        })
                        .sorted(
                                Comparator.comparing(
                                        VentaPorDiaResponse::getFecha
                                )
                        )
                        .toList();

        return new ReporteResumenResponse(
                conteos.get(EstadoVenta.PENDIENTE),
                conteos.get(EstadoVenta.APROBADA),
                conteos.get(EstadoVenta.RECHAZADA),
                montoTotalAprobadas,
                ventasPorDia
        );
    }

    public LocalDateTime calcularDesdePeriodo(
            String periodo,
            LocalDate fecha
    ) {

        if (periodo == null || periodo.isBlank()) {
            return null;
        }

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha es obligatoria cuando se indica periodo"
            );
        }

        return switch (periodo.toUpperCase()) {

            case "DIA" ->
                    fecha.atStartOfDay();

            case "MES" ->
                    YearMonth.from(fecha)
                            .atDay(1)
                            .atStartOfDay();

            default ->
                    throw new IllegalArgumentException(
                            "Periodo inválido. Use DIA o MES"
                    );
        };
    }

    public LocalDateTime calcularHastaPeriodo(
            String periodo,
            LocalDate fecha
    ) {

        if (periodo == null || periodo.isBlank()) {
            return null;
        }

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha es obligatoria cuando se indica periodo"
            );
        }

        return switch (periodo.toUpperCase()) {

            case "DIA" ->
                    fecha.plusDays(1)
                            .atStartOfDay()
                            .minusNanos(1);

            case "MES" ->
                    YearMonth.from(fecha)
                            .plusMonths(1)
                            .atDay(1)
                            .atStartOfDay()
                            .minusNanos(1);

            default ->
                    throw new IllegalArgumentException(
                            "Periodo inválido. Use DIA o MES"
                    );
        };
    }
}