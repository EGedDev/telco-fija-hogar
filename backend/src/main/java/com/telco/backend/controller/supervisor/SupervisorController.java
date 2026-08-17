package com.telco.backend.controller.supervisor;

import com.telco.backend.dto.venta.VentaResponse;
import com.telco.backend.entity.Usuario;
import com.telco.backend.enums.EstadoVenta;
import com.telco.backend.service.supervisor.SupervisorService;
import com.telco.backend.service.usuario.UsuarioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ventas")
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final UsuarioService usuarioService;

    public SupervisorController(
            SupervisorService supervisorService,
            UsuarioService usuarioService
    ) {
        this.supervisorService = supervisorService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/equipo")
    public ResponseEntity<List<VentaResponse>> listarVentasEquipo(
            Authentication authentication,

            @RequestParam(required = false)
            EstadoVenta estado,

            @RequestParam(required = false)
            Long agenteId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime desde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime hasta
    ) {

        Usuario supervisor =
                usuarioService.obtenerSupervisorActivo(
                        authentication.getName()
                );

        return ResponseEntity.ok(
                supervisorService.listarVentasEquipo(
                        supervisor,
                        estado,
                        agenteId,
                        desde,
                        hasta
                )
        );
    }
}