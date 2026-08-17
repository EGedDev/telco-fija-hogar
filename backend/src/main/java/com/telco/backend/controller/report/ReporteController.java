package com.telco.backend.controller.report;

import com.telco.backend.dto.report.ReporteResumenResponse;
import com.telco.backend.entity.Usuario;
import com.telco.backend.service.report.ReporteService;
import com.telco.backend.service.usuario.UsuarioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final UsuarioService usuarioService;

    public ReporteController(
            ReporteService reporteService,
            UsuarioService usuarioService
    ) {
        this.reporteService = reporteService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/resumen")
    public ResponseEntity<ReporteResumenResponse> resumen(
            Authentication authentication,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime desde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime hasta,

            @RequestParam(required = false)
            String periodo,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha
    ) {

        Usuario supervisor =
                usuarioService.obtenerSupervisorActivo(
                        authentication.getName()
                );

        if (periodo != null && !periodo.isBlank()) {

            desde = reporteService.calcularDesdePeriodo(
                    periodo,
                    fecha
            );

            hasta = reporteService.calcularHastaPeriodo(
                    periodo,
                    fecha
            );
        }

        if ((desde == null) != (hasta == null)) {
            throw new IllegalArgumentException(
                    "Debe proporcionar desde y hasta juntos"
            );
        }

        return ResponseEntity.ok(
                reporteService.generarResumen(
                        supervisor,
                        desde,
                        hasta
                )
        );
    }
}