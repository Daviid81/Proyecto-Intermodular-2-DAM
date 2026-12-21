ALTER TABLE configuracion
    ADD COLUMN limite_diario_laborable_segundos BIGINT NOT NULL DEFAULT 3600,
    ADD COLUMN limite_diario_fin_de_semana_segundos BIGINT NOT NULL DEFAULT 7200,
    ADD COLUMN bonificacion_manual_segundos BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN maximo_bonificacion_trivial_diaria_segundos BIGINT NOT NULL DEFAULT 0;

UPDATE configuracion
SET limite_diario_laborable_segundos = tiempo_semana::BIGINT * 60,
    limite_diario_fin_de_semana_segundos = tiempo_finde::BIGINT * 60;

ALTER TABLE configuracion
    ADD CONSTRAINT ck_config_limite_laborable_segundos
        CHECK (limite_diario_laborable_segundos >= 0),
    ADD CONSTRAINT ck_config_limite_fin_semana_segundos
        CHECK (limite_diario_fin_de_semana_segundos >= 0),
    ADD CONSTRAINT ck_config_bonificacion_manual_segundos
        CHECK (bonificacion_manual_segundos >= 0),
    ADD CONSTRAINT ck_config_maximo_trivial_diario_segundos
        CHECK (maximo_bonificacion_trivial_diaria_segundos >= 0);

INSERT INTO configuracion (id_menor)
SELECT m.id_menor
FROM menor m
LEFT JOIN configuracion c ON c.id_menor = m.id_menor
WHERE c.id_config IS NULL;

CREATE FUNCTION crear_configuracion_menor() RETURNS trigger AS $$
BEGIN
    INSERT INTO configuracion (id_menor) VALUES (NEW.id_menor);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_menor_crear_configuracion
    AFTER INSERT ON menor
    FOR EACH ROW EXECUTE FUNCTION crear_configuracion_menor();

ALTER TABLE registro_uso
    ADD COLUMN segundos_usados BIGINT NOT NULL DEFAULT 0;

UPDATE registro_uso
SET segundos_usados = minutos_usados::BIGINT * 60;

ALTER TABLE registro_uso
    ADD CONSTRAINT ck_registro_uso_segundos_no_negativos
        CHECK (segundos_usados >= 0);

CREATE TABLE telemetria_recibida (
    id_telemetria BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_dispositivo BIGINT NOT NULL
        REFERENCES dispositivo (id_dispositivo) ON DELETE CASCADE,
    clave_idempotencia UUID NOT NULL,
    marca_temporal TIMESTAMP NOT NULL,
    huella_contenido VARCHAR(64) NOT NULL,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMP NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_telemetria_dispositivo_clave
        UNIQUE (id_dispositivo, clave_idempotencia)
);

CREATE INDEX idx_telemetria_dispositivo_marca
    ON telemetria_recibida (id_dispositivo, marca_temporal DESC);
