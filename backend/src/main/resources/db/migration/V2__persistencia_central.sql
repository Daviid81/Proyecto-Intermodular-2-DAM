ALTER TABLE tutor
    ADD COLUMN actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE menor
    ADD CONSTRAINT uq_menor_id_tutor UNIQUE (id_menor, id_tutor);

ALTER TABLE configuracion
    ADD COLUMN creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE aplicacion
    ADD COLUMN creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE registro_uso
    ADD COLUMN creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE cuestionario
    ADD COLUMN actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN recompensa_aplicada BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE cuestionario
SET recompensa_aplicada = TRUE
WHERE minutos_ganados > 0;

CREATE TABLE dispositivo (
    id_dispositivo BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_tutor BIGINT NOT NULL,
    id_menor BIGINT NOT NULL UNIQUE,
    identificador VARCHAR(100) NOT NULL UNIQUE,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_dispositivo_tutor
        FOREIGN KEY (id_tutor) REFERENCES tutor (id_tutor) ON DELETE CASCADE,
    CONSTRAINT fk_dispositivo_menor_tutor
        FOREIGN KEY (id_menor, id_tutor)
        REFERENCES menor (id_menor, id_tutor) ON DELETE CASCADE
);
CREATE INDEX idx_dispositivo_familia ON dispositivo (id_tutor, id_dispositivo);

INSERT INTO dispositivo (id_tutor, id_menor, identificador)
SELECT id_tutor, id_menor, id_dispositivo
FROM menor
WHERE id_dispositivo IS NOT NULL;

CREATE TABLE solicitud_tiempo (
    id_solicitud BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_tutor BIGINT NOT NULL,
    id_menor BIGINT NOT NULL,
    minutos_solicitados INTEGER NOT NULL CHECK (minutos_solicitados > 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
        CHECK (estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'EXPIRADA')),
    resuelta_en TIMESTAMP,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_solicitud_tiempo_menor_tutor
        FOREIGN KEY (id_menor, id_tutor)
        REFERENCES menor (id_menor, id_tutor) ON DELETE CASCADE
);
CREATE INDEX idx_solicitud_familia_estado
    ON solicitud_tiempo (id_tutor, estado, creado_en DESC);
CREATE INDEX idx_solicitud_menor_creado
    ON solicitud_tiempo (id_menor, creado_en DESC);

CREATE TABLE codigo_vinculacion (
    id_codigo BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_tutor BIGINT NOT NULL,
    id_menor BIGINT NOT NULL,
    codigo_hash VARCHAR(128) NOT NULL UNIQUE,
    expira_en TIMESTAMP NOT NULL,
    usado_en TIMESTAMP,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_codigo_menor_tutor
        FOREIGN KEY (id_menor, id_tutor)
        REFERENCES menor (id_menor, id_tutor) ON DELETE CASCADE
);
CREATE INDEX idx_codigo_vigente_hash
    ON codigo_vinculacion (codigo_hash, expira_en)
    WHERE usado_en IS NULL;

CREATE INDEX idx_cuestionario_menor_fecha
    ON cuestionario (id_menor, fecha_inicio);
