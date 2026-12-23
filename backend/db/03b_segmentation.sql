-- Segmentación: empresa o contacto individual, etiquetas del contacto y categoría de campaña.
-- Puede ejecutarse más de una vez. En BelseMailsDemo, si aún está el ejemplo de ferias, lo reemplaza.
BEGIN;

ALTER TABLE contact ADD COLUMN IF NOT EXISTS client_kind varchar(20);
UPDATE contact SET client_kind = 'INDIVIDUAL' WHERE client_kind IS NULL;
ALTER TABLE contact ALTER COLUMN client_kind SET DEFAULT 'INDIVIDUAL';
ALTER TABLE contact ALTER COLUMN client_kind SET NOT NULL;
ALTER TABLE contact ALTER COLUMN company_id DROP NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'contact_client_kind_check') THEN
        ALTER TABLE contact ADD CONSTRAINT contact_client_kind_check
            CHECK (client_kind IN ('COMPANY', 'INDIVIDUAL'));
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'contact_company_kind') THEN
        ALTER TABLE contact ADD CONSTRAINT contact_company_kind
            CHECK (client_kind <> 'COMPANY' OR company_id IS NOT NULL);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS contact_tag (
    contact_id integer NOT NULL REFERENCES contact(contact_id) ON DELETE CASCADE,
    tag_id integer NOT NULL REFERENCES tag(tag_id),
    PRIMARY KEY (contact_id, tag_id)
);
CREATE INDEX IF NOT EXISTS idx_contact_tag_tag ON contact_tag(tag_id);

ALTER TABLE campaign ADD COLUMN IF NOT EXISTS campaign_category varchar(40);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'campaign_category_check') THEN
        ALTER TABLE campaign ADD CONSTRAINT campaign_category_check
            CHECK (campaign_category IS NULL OR campaign_category IN (
                'BIENVENIDA', 'TECNOLOGICA', 'ESCOLAR', 'SALUD', 'BELLEZA', 'EMPRESARIAL', 'GENERAL'
            ));
    END IF;
END $$;

DO $$
BEGIN
    IF current_database() = 'BelseMailsDemo'
       AND EXISTS (SELECT 1 FROM tag WHERE tag_name = 'Ferias') THEN
        DELETE FROM mailing_attempt;
        DELETE FROM mailing_delivery;
        DELETE FROM mailing_job;
        DELETE FROM contact_tag;
        DELETE FROM contact;
        DELETE FROM company_tag;
        DELETE FROM company;
        DELETE FROM tag;
        DELETE FROM campaign;

        INSERT INTO tag (tag_name) VALUES
            ('Salud'), ('Escolar'), ('Empresarial'), ('Belleza'), ('Tecnología'),
            ('Kits de bienvenida'), ('Kit de tecnología');

        INSERT INTO company (ruc, company_name) VALUES
            ('20000000001', 'Clínica Sur'),
            ('20000000002', 'Colegio Norte'),
            ('20000000003', 'Belse Beauty'),
            ('20000000004', 'Andina Tech');

        INSERT INTO company_tag (company_id, tag_id)
        SELECT company_id, tag_id
        FROM (VALUES
            ('Clínica Sur', 'Salud'),
            ('Colegio Norte', 'Escolar'),
            ('Belse Beauty', 'Belleza'),
            ('Andina Tech', 'Tecnología')
        ) AS sample(company, tag)
        JOIN company c ON c.company_name = sample.company
        JOIN tag t ON t.tag_name = sample.tag;

        INSERT INTO contact (contact_name, contact_email, contact_type, client_kind, accepts_emails, company_id, sales_advisor_id)
        SELECT sample.name, sample.email, 'COMMERCIAL', sample.kind, sample.opt_in, c.company_id, s.sales_advisor_id
        FROM (VALUES
            ('Clínica Sur', 'clinica@ejemplo.test', 'COMPANY', true, 'Clínica Sur', 'andrea@belse.demo.test'),
            ('Lucía', 'lucia@ejemplo.test', 'INDIVIDUAL', true, 'Colegio Norte', 'andrea@belse.demo.test'),
            ('Pedro', 'pedro@ejemplo.test', 'INDIVIDUAL', true, 'Andina Tech', 'mateo@belse.demo.test'),
            ('Rosa', 'rosa@ejemplo.test', 'INDIVIDUAL', true, NULL, 'andrea@belse.demo.test'),
            ('Daniela', 'daniela@ejemplo.test', 'INDIVIDUAL', false, 'Belse Beauty', 'mateo@belse.demo.test'),
            ('Andina Tech', 'andina@ejemplo.test', 'COMPANY', true, 'Andina Tech', 'mateo@belse.demo.test')
        ) AS sample(name, email, kind, opt_in, company, advisor)
        LEFT JOIN company c ON c.company_name = sample.company
        JOIN sales_advisor s ON s.commercial_email = sample.advisor;

        INSERT INTO contact_tag (contact_id, tag_id)
        SELECT contact_id, tag_id
        FROM (VALUES
            ('lucia@ejemplo.test', 'Kits de bienvenida'),
            ('pedro@ejemplo.test', 'Kit de tecnología'),
            ('rosa@ejemplo.test', 'Tecnología'),
            ('daniela@ejemplo.test', 'Belleza'),
            ('daniela@ejemplo.test', 'Tecnología')
        ) AS sample(email, tag)
        JOIN contact c ON c.contact_email = sample.email
        JOIN tag t ON t.tag_name = sample.tag;

        INSERT INTO campaign (campaign_name, subject, campaign_content, campaign_structure, campaign_category, template_id)
        SELECT 'Campaña tecnológica', 'Merchandising para equipos de tecnología',
               'Conoce los kits de tecnología y bienvenida de BelseMerch. Escríbenos para coordinar una presentación.',
               html_structure, 'TECNOLOGICA', template_id
        FROM template WHERE template_name = 'Invitación BelseMerch';
    END IF;
END $$;

COMMIT;
