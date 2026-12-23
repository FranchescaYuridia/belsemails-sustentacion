-- Matriz de roles. Puede ejecutarse más de una vez.
-- Sistemas: acceso completo a lo que ya existe.
-- Marketing: consulta clientes, gestiona bajas, plantillas, campañas y envíos.
-- Asesor comercial: su cartera, etiquetas nuevas, plantillas en consulta y el recorrido de envío.
BEGIN;

INSERT INTO system_permission (permission_name)
SELECT 'CLIENT_OPT_OUT'
WHERE NOT EXISTS (SELECT 1 FROM system_permission WHERE permission_name = 'CLIENT_OPT_OUT');

DELETE FROM role_permission rp
USING belse_role r
WHERE rp.role_id = r.role_id
  AND r.role_name IN ('SISTEMAS', 'MARKETING', 'ASESOR', 'ASESOR_COMERCIAL');

INSERT INTO role_permission (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM belse_role r
CROSS JOIN system_permission p
WHERE r.role_name = 'SISTEMAS'
  AND p.permission_name IN (
      'TEMPLATE_READ', 'TEMPLATE_CREATE', 'TEMPLATE_UPDATE', 'TEMPLATE_DELETE',
      'CAMPAIGN_READ', 'CAMPAIGN_CREATE', 'CAMPAIGN_UPDATE', 'CAMPAIGN_DELETE',
      'CLIENT_READ', 'CLIENT_CREATE', 'CLIENT_UPDATE', 'CLIENT_DELETE',
      'CLIENT_PORTFOLIO_READ', 'CLIENT_OPT_OUT',
      'MAILING_READ', 'MAILING_SEND'
  );

INSERT INTO role_permission (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM belse_role r
CROSS JOIN system_permission p
WHERE r.role_name = 'MARKETING'
  AND p.permission_name IN (
      'TEMPLATE_READ', 'TEMPLATE_CREATE', 'TEMPLATE_UPDATE', 'TEMPLATE_DELETE',
      'CAMPAIGN_READ', 'CAMPAIGN_CREATE', 'CAMPAIGN_UPDATE', 'CAMPAIGN_DELETE',
      'CLIENT_READ', 'CLIENT_OPT_OUT',
      'MAILING_READ', 'MAILING_SEND'
  );

INSERT INTO role_permission (role_id, permission_id)
SELECT r.role_id, p.permission_id
FROM belse_role r
CROSS JOIN system_permission p
WHERE r.role_name IN ('ASESOR', 'ASESOR_COMERCIAL')
  AND p.permission_name IN (
      'TEMPLATE_READ',
      'CAMPAIGN_READ', 'CAMPAIGN_CREATE', 'CAMPAIGN_UPDATE',
      'CLIENT_PORTFOLIO_READ', 'CLIENT_CREATE', 'CLIENT_UPDATE', 'CLIENT_DELETE',
      'MAILING_READ', 'MAILING_SEND'
  );

COMMIT;
