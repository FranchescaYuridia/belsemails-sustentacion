import { useContext } from "react";
import { Link } from "react-router";

import { AuthContext } from "../../context/AuthContext";
import { useAsyncData } from "../../hooks/useAsyncData";
import { getPortfolio } from "../../services/clientService";
import { getMailingSummary } from "../../services/mailingService";
import { companyLabel } from "../../utils/clientLabels";
import { dateLabel, statusLabel } from "../mailings/mailingLabels";
import "../../styles/Clients.css";
import "../../styles/Home.css";

function Shortcut({ to, title, detail }) {
  return (
    <Link className="home-shortcut" to={to}>
      <strong>{title}</strong>
      <span>{detail}</span>
    </Link>
  );
}

function AllowedShortcut({ permission, ...props }) {
  const { hasPermission } = useContext(AuthContext);
  if (!hasPermission(permission)) {
    return null;
  }
  return <Shortcut {...props} />;
}

function ShortcutGroup({ title, children }) {
  return (
    <section className="home-group">
      <h2>{title}</h2>
      <div className="home-shortcuts">{children}</div>
    </section>
  );
}

function MailingLines({ items, empty }) {
  if (!items?.length) {
    return <p className="clients-muted">{empty}</p>;
  }

  return (
    <ul className="home-list">
      {items.map((job) => (
        <li key={job.jobId}>
          <Link to={`/mailings/${job.jobId}`}>{job.campaignName}</Link>
          <span>{dateLabel(job.scheduledAt)} · {statusLabel(job)}</span>
        </li>
      ))}
    </ul>
  );
}

function MailingSections() {
  const { data, error, loading } = useAsyncData(getMailingSummary);

  return (
    <>
      {error && <p className="clients-muted">{error}</p>}
      {loading && <p className="clients-muted">Cargando envíos…</p>}
      <section className="home-group">
        <h2>Próximos envíos programados</h2>
        {data && (
          <MailingLines items={data.upcoming} empty="No hay envíos programados." />
        )}
      </section>
      <section className="home-group">
        <h2>Envíos recientes</h2>
        {data && (
          <MailingLines items={data.recent} empty="Aún no hay envíos." />
        )}
        <Link className="home-more" to="/mailings">Ver historial completo</Link>
      </section>
    </>
  );
}

function MarketingHome() {
  return (
    <>
      <ShortcutGroup title="Tareas">
        <AllowedShortcut permission="CAMPAIGN_CREATE" to="/campaigns/create" title="Crear campaña" detail="Asunto, texto y plantilla lista." />
        <AllowedShortcut permission="MAILING_SEND" to="/mailings/new" title="Nuevo envío" detail="Filtra carteras y etiquetas, y envía." />
        <AllowedShortcut permission="TEMPLATE_CREATE" to="/templates/create" title="Nueva plantilla" detail="Arma el diseño del correo." />
        <AllowedShortcut permission="TEMPLATE_READ" to="/templates" title="Plantillas" detail="Consulta, edita o archiva las existentes." />
        <AllowedShortcut permission="CLIENT_READ" to="/clients" title="Clientes" detail="Empresas y contactos de todas las carteras." />
        <AllowedShortcut permission="CLIENT_READ" to="/clients/tags" title="Etiquetas" detail="Crea y ordena sectores y productos." />
        <AllowedShortcut permission="CAMPAIGN_READ" to="/campaigns" title="Campañas" detail="Abre las campañas ya guardadas." />
        <AllowedShortcut permission="MAILING_READ" to="/mailings" title="Historial de envíos" detail="Todos los envíos, no solo los tres últimos." />
      </ShortcutGroup>
      <MailingSections />
    </>
  );
}

function ComercialHome() {
  const contacts = useAsyncData(getPortfolio);
  const rows = contacts.data ?? [];
  const accepting = rows.filter((contact) => contact.acceptsEmails).length;
  const countLabel = rows.length === 1 ? "1 contacto" : `${rows.length} contactos`;
  const mailLabel = accepting === 1 ? "1 acepta correos" : `${accepting} aceptan correos`;

  return (
    <>
      <ShortcutGroup title="Tareas">
        <Shortcut to="/portfolio" title="Mi cartera" detail="Empresas y personas asignadas a tu cuenta." />
        <Shortcut to="/portfolio?registrar=1" title="Registrar contacto" detail="Alta de una empresa o una persona." />
        <AllowedShortcut permission="CAMPAIGN_CREATE" to="/campaigns/create" title="Crear campaña" detail="Asunto, texto y una plantilla existente." />
        <AllowedShortcut permission="MAILING_SEND" to="/mailings/new" title="Nuevo envío" detail="Envía solo a los contactos de tu cartera." />
        <Shortcut to="/templates" title="Plantillas" detail="Consulta las plantillas ya publicadas." />
        <Shortcut to="/mailings" title="Historial de envíos" detail="Todos los envíos que puedes consultar." />
      </ShortcutGroup>

      <section className="home-group">
        <h2>Contactos</h2>
        {contacts.loading && <p className="clients-muted">Cargando contactos…</p>}
        {contacts.error && <p className="clients-muted">{contacts.error}</p>}
        {contacts.data && (
          <p className="home-count">{countLabel} · {mailLabel}</p>
        )}
        {rows.length > 0 && (
          <ul className="home-list">
            {rows.map((contact) => (
              <li key={contact.contactId}>
                <span>
                  <strong>{contact.contactName}</strong>
                  {" · "}
                  {companyLabel(contact.companyName)}
                </span>
                <span>{contact.acceptsEmails ? "Acepta correos" : "No acepta correos"}</span>
              </li>
            ))}
          </ul>
        )}
      </section>

      <MailingSections />
    </>
  );
}

function SistemasHome() {
  return (
    <>
      <ShortcutGroup title="Administración">
        <Shortcut to="/users" title="Usuarios y permisos" detail="Crear cuentas, cambiar su rol o quitarles el acceso." />
        <Shortcut to="/clients" title="Empresas" detail="Consulta y edita el catálogo." />
        <Shortcut to="/clients/contacts" title="Contactos" detail="Todas las carteras, no solo una." />
        <Shortcut to="/clients/tags" title="Etiquetas" detail="Crea, renombra o elimina sectores." />
      </ShortcutGroup>
      <ShortcutGroup title="Preparar un envío">
        <Shortcut to="/templates/create" title="Nueva plantilla" detail="Diseño del correo y sus variables." />
        <Shortcut to="/campaigns/create" title="Crear campaña" detail="Asunto, texto y plantilla lista." />
        <Shortcut to="/mailings/new" title="Nuevo envío" detail="Elige destinatarios y envía o programa." />
      </ShortcutGroup>
      <ShortcutGroup title="Revisar">
        <Shortcut to="/templates" title="Plantillas" detail="Las que ya están listas para usarse." />
        <Shortcut to="/campaigns" title="Campañas" detail="Campañas guardadas de todo el panel." />
        <Shortcut to="/mailings" title="Historial de envíos" detail="Estado de cada envío, no solo el resumen." />
      </ShortcutGroup>
      <MailingSections />
    </>
  );
}

export default function HomePage() {
  const { authorities } = useContext(AuthContext);
  let content = <p>Tu cuenta aún no tiene permisos asignados.</p>;

  if (authorities.includes("ROLE_SISTEMAS")) {
    content = <SistemasHome />;
  } else if (authorities.includes("ROLE_MARKETING")) {
    content = <MarketingHome />;
  } else if (
    authorities.includes("ROLE_ASESOR_COMERCIAL")
    || authorities.includes("ROLE_ASESOR")
  ) {
    content = <ComercialHome />;
  }

  return (
    <section className="clients-page home-page">
      <h1 className="templates-title">Inicio</h1>
      {content}
    </section>
  );
}
