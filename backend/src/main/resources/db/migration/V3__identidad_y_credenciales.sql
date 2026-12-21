ALTER TABLE tutor
    ADD COLUMN firebase_uid VARCHAR(128);

CREATE UNIQUE INDEX uq_tutor_firebase_uid
    ON tutor (firebase_uid)
    WHERE firebase_uid IS NOT NULL;

ALTER TABLE dispositivo
    ADD COLUMN token_hash VARCHAR(64),
    ADD COLUMN token_expira_en TIMESTAMP,
    ADD COLUMN revocado_en TIMESTAMP;

CREATE UNIQUE INDEX uq_dispositivo_token_hash
    ON dispositivo (token_hash)
    WHERE token_hash IS NOT NULL;

CREATE INDEX idx_dispositivo_token_vigente
    ON dispositivo (token_hash, token_expira_en)
    WHERE token_hash IS NOT NULL AND revocado_en IS NULL;
