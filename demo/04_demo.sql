BEGIN;

DO $$
BEGIN
    IF lower(current_database()) <> 'belsemailsdemo' THEN
        RAISE EXCEPTION 'Aplica estos datos solo en la base BelseMailsDemo.';
    END IF;
END $$;

INSERT INTO belse_user (user_name, email, password_hash, role_id)
SELECT account.name, account.email, '$2a$10$WJN0hzMrXcjD1Cl28fHP2.JjWXoGU8zrvJ1S2DxdvBdX.YWJlHFZS', role_id
FROM (VALUES
    ('Sistemas Demo', 'sistemas@belse.demo.test', 'SISTEMAS'),
    ('Marketing Demo', 'marketing@belse.demo.test', 'MARKETING'),
    ('Andrea Demo', 'andrea@belse.demo.test', 'ASESOR_COMERCIAL'),
    ('Mateo Demo', 'mateo@belse.demo.test', 'ASESOR_COMERCIAL')
) AS account(name, email, role)
JOIN belse_role r ON r.role_name = account.role;

INSERT INTO sales_advisor (user_id, commercial_email)
SELECT u.user_id, u.email
FROM belse_user u JOIN belse_role r USING (role_id)
WHERE r.role_name = 'ASESOR_COMERCIAL';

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

INSERT INTO template (template_name, description, html_structure, status)
VALUES ('Invitación BelseMerch', 'Plantilla para la demostración', $html$
<div style="font-family: Arial; padding: 24px;">
  <h1 data-block-type="campaignTitle">{{CAMPAIGN_NAME}}</h1>
  <p data-block-type="text">Hola {{CONTACT_NAME}}, de {{COMPANY_NAME}}.</p>
  <div data-block-type="campaignContent">{{CAMPAIGN_CONTENT}}</div>
  <p data-block-type="text">Tu contacto comercial es {{COMMERCIAL_EMAIL}}.</p>
</div>
$html$, 'READY');

INSERT INTO template_variable (template_id, variable_id)
SELECT template_id, variable_id FROM template CROSS JOIN variable
WHERE template_name = 'Invitación BelseMerch'
  AND variable_name IN ('CAMPAIGN_NAME', 'CAMPAIGN_CONTENT', 'CONTACT_NAME', 'COMPANY_NAME', 'COMMERCIAL_EMAIL');

INSERT INTO campaign (campaign_name, subject, campaign_content, campaign_structure, campaign_category, template_id)
SELECT 'Campaña tecnológica', 'Merchandising para equipos de tecnología',
       'Conoce los kits de tecnología y bienvenida de BelseMerch. Escríbenos para coordinar una presentación.',
       html_structure, 'TECNOLOGICA', template_id
FROM template WHERE template_name = 'Invitación BelseMerch';

COMMIT;
