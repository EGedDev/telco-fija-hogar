package com.telco.backend.specification;

import com.telco.backend.entity.Venta;
import com.telco.backend.enums.EstadoVenta;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class VentaSpecifications {

    private VentaSpecifications() {
    }

    public static Specification<Venta> porAgenteId(Long agenteId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("agente").get("id"),
                        agenteId
                );
    }

    public static Specification<Venta> porSupervisorId(Long supervisorId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("agente")
                                .get("supervisor")
                                .get("id"),
                        supervisorId
                );
    }

    public static Specification<Venta> porEstado(EstadoVenta estado) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("estado"),
                        estado
                );
    }

    public static Specification<Venta> desde(LocalDateTime desde) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("fechaRegistro"),
                        desde
                );
    }

    public static Specification<Venta> hasta(LocalDateTime hasta) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("fechaRegistro"),
                        hasta
                );
    }
}