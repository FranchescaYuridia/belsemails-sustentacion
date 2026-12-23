# Demostración local de BelseMails

Abre Docker Desktop, extrae todo el ZIP y ejecuta desde la carpeta raíz:

```powershell
docker compose -f demo/compose.yaml up
```

La primera apertura descarga las dependencias del backend y frontend. Deja esta terminal abierta. Entra al [panel de la demo](http://localhost:15173) y abre [Mailpit](http://localhost:18025) en otra pestaña. La demo usa una base y un servidor SMTP propios, con correos ficticios en dominios de prueba.

| Cuenta | Correo |
| --- | --- |
| Sistemas | `sistemas@belse.demo.test` |
| Marketing | `marketing@belse.demo.test` |
| Asesora comercial | `andrea@belse.demo.test` |

La contraseña de las tres cuentas locales es `BelseDemo2026!`.

## Recorrido para sustentar

1. Entra como Marketing. El inicio muestra **Crear campaña**, los envíos programados y los tres más recientes. Abre **Plantillas** y **Campañas** para mostrar la campaña tecnológica precargada.
2. En **Envíos → Destinatarios**, elige **Tecnología** o un asesor. Puedes combinar ambos filtros. La lista se actualiza sola: Tecnología muestra a Andina Tech, Pedro y Rosa. Daniela no aparece porque no acepta correos. Con **Solo empresas** queda Andina Tech. Con **Solo contactos individuales** quedan Pedro y Rosa. Elige la campaña tecnológica, al lado de los filtros, para el envío.
3. Selecciona la campaña tecnológica. Puedes programarla para el siguiente minuto o elegir **Ahora** para mostrar de inmediato el cupo. Abre el detalle del envío y pulsa **Actualizar**. Verás dos correos aceptados y el tercero pendiente. Después de que se libere el cupo, actualiza para ver el tercero.
4. Abre un mensaje en Mailpit y muestra el nombre, la empresa y el correo del asesor. Rosa figura como Sin empresa. Si enseñas el enlace de baja, puedes abrirlo y confirmar para comprobar que ese contacto queda excluido de futuras selecciones.
5. Entra como Marketing, abre **Clientes → Contactos** y usa **Dar de baja** en un contacto. Marketing consulta clientes y etiquetas, y no edita el resto de la ficha.
6. Entra como Andrea. El inicio muestra **Mi cartera**, cuántos contactos tiene y **Registrar contacto**. En Contactos verás Clínica Sur, Lucía y Rosa. Puede consultar plantillas, pero no crearlas ni administrar etiquetas. En **Envíos → Destinatarios** envía solo a su cartera. No ve los contactos de Mateo.

En este entorno de demostración el cupo es **2 intentos cada 20 segundos**, para observar el avance en vivo. La configuración estándar del sistema es **100 intentos cada 2 horas**. El ensayo local muestra que el envío, el historial y la espera automática funcionan. Los porcentajes de tu tesis son metas que se contrastarán con campañas reales.

Para detener los servicios usa `docker compose -f demo/compose.yaml stop`. Puedes volver a iniciarlos con el mismo comando `up`.
