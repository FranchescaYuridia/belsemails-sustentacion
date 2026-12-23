BEGIN;

-- La cola guarda una copia del correo y del destinatario para preservar cada envío.
CREATE TABLE IF NOT EXISTS mailing_job (
    job_id uuid PRIMARY KEY,
    actor_id integer NOT NULL,
    campaign_id integer NOT NULL,
    campaign_name varchar(255) NOT NULL,
    subject varchar(255) NOT NULL,
    scheduled_at timestamptz NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS mailing_delivery (
    token uuid PRIMARY KEY,
    job_id uuid NOT NULL REFERENCES mailing_job(job_id),
    contact_id integer NOT NULL,
    recipient_name varchar(200) NOT NULL,
    recipient_email varchar(100) NOT NULL,
    html text NOT NULL,
    status varchar(12) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING','SENDING','SENT','FAILED','SKIPPED','CANCELLED','REVIEW')),
    attempts integer NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    next_attempt_at timestamptz NOT NULL,
    claimed_at timestamptz,
    finished_at timestamptz,
    reason varchar(255),
    UNIQUE (job_id, contact_id)
);
CREATE INDEX IF NOT EXISTS idx_mailing_delivery_pending
    ON mailing_delivery (next_attempt_at, token) WHERE status = 'PENDING';
CREATE INDEX IF NOT EXISTS idx_mailing_delivery_claimed
    ON mailing_delivery (claimed_at) WHERE status = 'SENDING';
CREATE INDEX IF NOT EXISTS idx_mailing_job_history ON mailing_job (created_at DESC, job_id DESC);

CREATE TABLE IF NOT EXISTS mailing_attempt (
    token uuid NOT NULL REFERENCES mailing_delivery(token),
    attempt_number integer NOT NULL,
    reserved_at timestamptz NOT NULL,
    PRIMARY KEY (token, attempt_number)
);
CREATE INDEX IF NOT EXISTS idx_mailing_attempt_reserved ON mailing_attempt (reserved_at);

INSERT INTO system_permission (permission_name)
SELECT name FROM unnest(ARRAY['MAILING_READ','MAILING_SEND','CLIENT_PORTFOLIO_READ']) AS wanted(name)
WHERE NOT EXISTS (SELECT 1 FROM system_permission WHERE permission_name = wanted.name);

INSERT INTO role_permission (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM belse_role r CROSS JOIN system_permission p
WHERE r.role_name IN ('SISTEMAS','MARKETING') AND p.permission_name IN ('MAILING_READ','MAILING_SEND')
ON CONFLICT DO NOTHING;


INSERT INTO role_permission (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM belse_role r CROSS JOIN system_permission p
WHERE r.role_name IN ('ASESOR', 'ASESOR_COMERCIAL') AND p.permission_name = 'CLIENT_PORTFOLIO_READ'
ON CONFLICT DO NOTHING;

COMMIT;
