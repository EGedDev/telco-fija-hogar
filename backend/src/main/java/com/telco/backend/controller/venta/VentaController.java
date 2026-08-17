package com.telco.backend.controller.venta;

import com.telco.backend.dto.venta.VentaCreateRequest;
import com.telco.backend.dto.venta.VentaResponse;
import com.telco.backend.entity.Usuario;
import com.telco.backend.entity.Venta;
import com.telco.backend.enums.EstadoVenta;
import com.telco.backend.service.usuario.UsuarioService;
import com.telco.backend.service.venta.VentaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final UsuarioService usuarioService;

    public VentaController(
            VentaService ventaService,
            UsuarioService usuarioService
    ) {
        this.ventaService = ventaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<VentaResponse> crearVenta(
            @Valid @RequestBody VentaCreateRequest request,
            Authentication authentication
    ) {

        Usuario agente =
                usuarioService.obtenerAgenteActivo(
                        authentication.getName()
                );

        Venta venta = ventaService.crearVenta(
                request,
                agente
        );

        return ResponseEntity
                .created(
                        URI.create(
                                "/api/v1/ventas/" + venta.getId()
                        )
                )
                .body(VentaResponse.fromEntity(venta));
    }

    @GetMapping("/mis-ventas")
    public ResponseEntity<Page<VentaResponse>> listarMisVentas(
            Authentication authentication,

            @RequestParam(required = false)
            EstadoVenta estado,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime desde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime hasta,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "fechaRegistro")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction
    ) {

        Usuario agente =
                usuarioService.obtenerAgenteActivo(
                        authentication.getName()
                );

        // Campos permitidos para ordenar
        Set<String> allowedSortFields = Set.of(
                "fechaRegistro",
                "monto",
                "estado",
                "codigoLlamada"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Campo de ordenamiento no permitido"
            );
        }

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        return ResponseEntity.ok(
                ventaService.listarMisVentas(
                        agente,
                        estado,
                        desde,
                        hasta,
                        pageable
                )
        );
    }

    @GetMapping("/pendientes")
    public ResponseEntity<Page<VentaResponse>> listarPendientes(
            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "fechaRegistro"
                )
        );

        return ResponseEntity.ok(
                ventaService.listarPendientes(pageable)
        );
    }

    @PostMapping("/{id}/aprobar")
    public ResponseEntity<VentaResponse> aprobarVenta(
            @PathVariable Long id
    ) {

        Venta venta = ventaService.aprobarVenta(id);

        return ResponseEntity.ok(
                VentaResponse.fromEntity(venta)
        );
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<VentaResponse> rechazarVenta(
            @PathVariable Long id,
            @RequestBody Map<String, String> request
    ) {

        Venta venta = ventaService.rechazarVenta(
                id,
                request.get("motivoRechazo")
        );

        return ResponseEntity.ok(
                VentaResponse.fromEntity(venta)
        );
    }
}