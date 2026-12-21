ALTER TABLE configuracion
    ADD COLUMN trivia_activada BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE cuestionario
    ADD COLUMN clave_idempotencia UUID,
    ADD COLUMN huella_peticion VARCHAR(64),
    ADD CONSTRAINT ck_cuestionario_clave_y_huella
        CHECK ((clave_idempotencia IS NULL) = (huella_peticion IS NULL));

CREATE UNIQUE INDEX uq_cuestionario_menor_clave_idempotencia
    ON cuestionario (id_menor, clave_idempotencia)
    WHERE clave_idempotencia IS NOT NULL;
