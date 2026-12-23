# BelseMails

Panel interno de BelseMerch para administrar plantillas, campañas, empresas, contactos, etiquetas y envíos. Usa Java 21 con Spring Boot, PostgreSQL y React con Vite.

Para sustentar con datos de ejemplo, abre [la guia de demostracion](demo/README.md).

## Probar en local

Necesitas JDK 21, Node.js 22 o 24 y Docker Compose, o una instalación local de PostgreSQL y un servidor SMTP de pruebas.

1. Define `DB_PASSWORD` en las terminales del backend y de Docker Compose. Ejecuta `docker compose up -d` en la raíz. Esto inicia PostgreSQL en el puerto 5432 y Mailpit en 1025, con bandeja web en http://localhost:8025. Las tablas, el catálogo de variables y los permisos iniciales se crean al iniciar un volumen nuevo.
2. Crea una cuenta de **SISTEMAS**. Ejecuta `PasswordHashGenerator` desde tu IDE con una contraseña elegida para la cuenta y copia el hash BCrypt que devuelve. Si usas Docker, ejecuta `docker compose exec postgres psql -U postgres -d BelseMailing -f /opt/belse/create_user.psql` desde la raíz. Con PostgreSQL local, ejecuta `psql -h localhost -U postgres -d BelseMailing -f backend/db/create_user.psql`. El script solicita correo y hash, y conserva las cuentas que ya existen. Para registrar un asesor añade `-v user_role=ASESOR_COMERCIAL -v "user_name=Nombre del asesor"` antes de `-f`. El correo comercial inicial del asesor será el correo de su cuenta.
3. Configura estas variables en la terminal o en el perfil de ejecución del backend.

   | Variable | Valor local |
   | --- | --- |
   | `DB_PASSWORD` | La contraseña definida para PostgreSQL |
   | `JWT_SECRET` | Una clave aleatoria codificada en Base64, con al menos 32 bytes antes de codificar |
   | `COOKIE_SECURE` | `false` para localhost sin HTTPS |
   | `MAIL_ENABLED` | `true` para enviar a Mailpit |

   En PowerShell puedes generar la clave de sesión con:

   ```powershell
   $jwtBytes = [byte[]]::new(48)
   $jwtRandom = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $jwtRandom.GetBytes($jwtBytes)
   $jwtRandom.Dispose()
   $env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
   $env:COOKIE_SECURE = "false"
   $env:MAIL_ENABLED = "true"
   ```

4. Desde `backend`, ejecuta `./mvnw spring-boot:run` (en Windows, `.\mvnw.cmd spring-boot:run`). La API escucha en http://localhost:8080/api/v1.
5. Desde `frontend`, ejecuta `npm ci` y `npm run dev`. Abre http://localhost:5173. Si la API usa otra URL, configura `VITE_API_BASE_URL` según `frontend/.env.example` y el origen permitido en `CORS_ALLOWED_ORIGINS`.

### Si ya tienes la base de BelseMails

Con el usuario de PostgreSQL que administra las tablas, aplica en orden `backend/db/01_client_permissions.sql`, `02_sessions.sql`, `03_delivery.sql`, `03b_segmentation.sql` y `03c_role_matrix.sql` a tu base existente. Estos scripts pueden volver a ejecutarse. Usa `00_schema.sql` únicamente para una instalación vacía. La cola nueva usa `mailing_job`, `mailing_delivery` y `mailing_attempt`. El historial anterior de `mailing` y `mailing_contact` permanece en esas tablas y no se importa al panel.

Luego, inicia sesión de nuevo para que el token incluya los permisos actualizados. `03c_role_matrix.sql` deja a **SISTEMAS** con todos los permisos existentes, a **MARKETING** con consulta de clientes, bajas de correo, plantillas, campañas y envíos a varias carteras, y al **ASESOR_COMERCIAL** con su cartera, consulta de plantillas y el envío solo a sus contactos. Crear, editar y eliminar etiquetas corresponde a Sistemas y Marketing. Verifica los nombres de los roles si tu instalación usa otros.

## Hacer un envío

1. Crea una plantilla **Lista** con el título, el contenido y al menos una variable de personalización. Crea la campaña con esa plantilla.
2. Registra un asesor, una empresa con su sector y sus contactos. Un contacto puede ser la empresa o una persona, con empresa o sin ella. En las etiquetas del contacto indica el sector o lo que más pide. Desde **Envíos → Destinatarios**, filtra por esas etiquetas y, si quieres, solo empresas o solo contactos individuales.
3. Los destinatarios aparecen al elegir el filtro. Selecciona la campaña y elige **Ahora** o indica una fecha futura. El sistema vuelve a validar los destinatarios y registra la copia personalizada de cada correo.
4. Consulta el estado en **Envíos** y abre la campaña para ver el resultado por contacto. Puedes cancelar los correos pendientes. Si un envío ya se está procesando, la cancelación solo afecta los pendientes.

Si un contacto cambia su dirección, se elimina o deja de aceptar correos antes de procesarse su entrega, se excluye. Cada correo incluye una página de confirmación de baja. La cola utiliza una ventana deslizante de 100 intentos SMTP por 2 horas de forma predeterminada, compartida entre las campañas. Un rechazo temporal confirmado puede reintentarse hasta completar tres intentos, con cinco minutos de espera y sujeto al cupo. Una interrupción con resultado incierto queda **Por verificar** para que puedas consultar los registros del proveedor antes de decidir un reenvío. **Aceptado por SMTP** significa que el servidor aceptó el mensaje.

## Conectar el SMTP de BelseMerch

Usa `SPRING_PROFILES_ACTIVE=prod` para un despliegue con HTTPS. Define `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `CORS_ALLOWED_ORIGINS` según el despliegue. Configura `MAIL_ENABLED=true`, `MAIL_FROM`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD` y `SMTP_AUTH=true` si el proveedor requiere autenticación. Selecciona `SMTP_STARTTLS=true` o `SMTP_SSL=true` según el puerto y el modo que indique el servidor. `MAIL_PUBLIC_API_URL` debe apuntar a la dirección HTTPS de la API publicada e incluir `/api/v1`, para que los contactos puedan abrir el enlace de baja.

Puedes ajustar `MAIL_LIMIT` y `MAIL_WINDOW` si cambia el cupo del proveedor. Si otro sistema usa la misma cuenta SMTP, coordina ambos cupos para que la suma quede dentro del límite del servidor. Guarda las credenciales en el entorno de ejecución.

## Arquitectura del envío

| Paquete | Responsabilidad |
| --- | --- |
| `delivery.domain` | Modelos de entrega y renderizado de variables |
| `delivery.application` | Casos de uso de programación y despacho, con puertos de persistencia y correo |
| `delivery.infrastructure` | Adaptadores PostgreSQL y SMTP, integración con módulos existentes y ejecución programada |
| `delivery.web` | API, permisos y página pública de baja |

Los casos de uso pueden probarse con un reloj fijo y adaptadores de prueba. El trabajador reserva una entrega y su cupo en una transacción corta, la confirma y después llama a SMTP. Al confirmar la programación, la interfaz envía un identificador que permite recuperar la misma operación si se repite la solicitud.

## Pruebas

- Backend unitario, desde `backend`: `./mvnw test`. En Windows usa `.\mvnw.cmd test`.
- Integración PostgreSQL: configura `BELSE_TEST_DB_URL`, `BELSE_TEST_DB_USER` y `BELSE_TEST_DB_PASSWORD` con una base de pruebas antes de ejecutar `./mvnw test`. La prueba crea y elimina un esquema aislado y comprueba la concurrencia, el cupo y la idempotencia de la cola.
- Arranque completo de Spring: habilita `BELSE_CONTEXT_TEST=true` con `DB_*` y `JWT_SECRET` configurados y los scripts ya aplicados.
- Frontend, desde `frontend`: `npm run lint` y `npm run build`.
- Verificación del correo: desde el panel crea y programa una campaña de prueba y abre la bandeja de Mailpit. Usa contactos de prueba y verifica el asunto, los datos personalizados y el enlace de baja.
