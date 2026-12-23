-- Permisos del modulo de clientes (empresas, contactos y etiquetas).
-- Ejecutalo UNA vez en pgAdmin (Query Tool) sobre la base BelseMailing. Se puede repetir sin problema.
--
-- 1) Crea los 4 permisos nuevos si todavia no existen.
-- 2) La consulta de clientes queda en quien ya crea campañas.
--    La matriz completa (bajas, cartera y envíos) está en 03c_role_matrix.sql.
--
-- Despues de ejecutarlo, cierra sesion y vuelve a entrar en la app para recibir el token nuevo.

INSERT INTO system_permission (permission_name)
SELECT wanted.name
FROM unnest(ARRAY['CLIENT_READ', 'CLIENT_CREATE', 'CLIENT_UPDATE', 'CLIENT_DELETE']) AS wanted(name)
WHERE NOT EXISTS (
    SELECT 1 FROM system_permission sp WHERE sp.permission_name = wanted.name
);

INSERT INTO role_permission (role_id, permission_id)
SELECT DISTINCT rp.role_id, client_perm.permission_id
FROM role_permission rp
JOIN system_permission campaign_perm
     ON campaign_perm.permission_id = rp.permission_id
    AND campaign_perm.permission_name = 'CAMPAIGN_CREATE'
CROSS JOIN system_permission client_perm
WHERE client_perm.permission_name = 'CLIENT_READ'
  AND NOT EXISTS (
      SELECT 1 FROM role_permission existing
      WHERE existing.role_id = rp.role_id
        AND existing.permission_id = client_perm.permission_id
  );

-- Comprobacion: debe listar cada rol con sus permisos CLIENT_*.
SELECT r.role_name, sp.permission_name
FROM belse_role r
JOIN role_permission rp ON rp.role_id = r.role_id
JOIN system_permission sp ON sp.permission_id = rp.permission_id
WHERE sp.permission_name LIKE 'CLIENT\_%'
ORDER BY r.role_name, sp.permission_name;

-- IMPORTANTE: para crear contactos hace falta al menos un asesor comercial (tabla sales_advisor),
-- porque contact.sales_advisor_id es obligatorio. Si la tabla esta vacia, crea uno asi
-- (cambia el correo del usuario y el correo comercial):
--
-- INSERT INTO sales_advisor (user_id, commercial_email)
-- SELECT user_id, 'ventas@tuempresa.com' FROM belse_user WHERE email = 'tu_usuario@correo.com';
