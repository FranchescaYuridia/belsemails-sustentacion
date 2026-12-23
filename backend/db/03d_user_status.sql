-- Cuenta activa o desactivada. Puede volver a ejecutarse.
BEGIN;

ALTER TABLE belse_user
    ADD COLUMN IF NOT EXISTS active boolean NOT NULL DEFAULT true;

COMMIT;
