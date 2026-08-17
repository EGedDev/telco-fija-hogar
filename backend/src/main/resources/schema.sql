DROP TABLE IF EXISTS ventas CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

CREATE TABLE usuarios (
                          id BIGSERIAL PRIMARY KEY,
                          username VARCHAR(50) NOT NULL UNIQUE,
                          password_hash VARCHAR(100) NOT NULL,
                          rol VARCHAR(20) NOT NULL,
                          supervisor_id BIGINT,
                          activo BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMP NOT NULL,
                          updated_at TIMESTAMP NOT NULL,

                          CONSTRAINT chk_usuario_rol
                              CHECK (rol IN ('ADMIN', 'AGENTE', 'BACKOFFICE', 'SUPERVISOR')),

                          CONSTRAINT fk_usuario_supervisor
                              FOREIGN KEY (supervisor_id)
                                  REFERENCES usuarios(id)
);

CREATE INDEX idx_usuario_supervisor_id
    ON usuarios(supervisor_id);

CREATE TABLE ventas (
                        id BIGSERIAL PRIMARY KEY,
                        agente_id BIGINT NOT NULL,
                        dni_cliente VARCHAR(11) NOT NULL,
                        nombre_cliente VARCHAR(150) NOT NULL,
                        telefono_cliente VARCHAR(9) NOT NULL,
                        direccion_cliente VARCHAR(200) NOT NULL,
                        plan_actual VARCHAR(100) NOT NULL,
                        plan_nuevo VARCHAR(100) NOT NULL,
                        codigo_llamada VARCHAR(50) NOT NULL UNIQUE,
                        producto VARCHAR(50) NOT NULL,
                        monto NUMERIC(12,2) NOT NULL,
                        estado VARCHAR(20) NOT NULL,
                        motivo_rechazo VARCHAR(500),
                        fecha_registro TIMESTAMP NOT NULL,
                        fecha_validacion TIMESTAMP,
                        created_at TIMESTAMP NOT NULL,
                        updated_at TIMESTAMP NOT NULL,

                        CONSTRAINT fk_venta_agente
                            FOREIGN KEY (agente_id)
                                REFERENCES usuarios(id),

                        CONSTRAINT chk_venta_estado
                            CHECK (estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA'))
);

CREATE INDEX idx_venta_agente_id
    ON ventas(agente_id);

CREATE INDEX idx_venta_estado
    ON ventas(estado);

CREATE INDEX idx_venta_fecha_registro
    ON ventas(fecha_registro);