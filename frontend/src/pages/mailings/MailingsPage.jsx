import { useCallback, useState } from "react";
import { Link } from "react-router";
import AllowIf from "../../components/auth/AllowIf";
import MailingsTabs from "../../components/mailings/MailingsTabs";
import Notice from "../../components/common/Notice";
import { useAsyncData } from "../../hooks/useAsyncData";
import { getMailings } from "../../services/mailingService";
import { dateLabel, statusLabel } from "./mailingLabels";
import "../../styles/Clients.css";
import "../../styles/Mailings.css";

export default function MailingsPage() {
  const [page, setPage] = useState(0);
  const loader = useCallback(() => getMailings(page), [page]);
  const { data, error, loading, reload } = useAsyncData(loader);

  return (
    <section className="clients-page">
      <header className="mailing-header">
        <h1 className="templates-title">Envíos</h1>
        <div className="mailing-actions">
          <button type="button" className="clients-button secondary" onClick={reload}>Actualizar</button>
          <AllowIf permission="MAILING_SEND">
            <Link className="clients-button" to="/mailings/new">Nuevo envío</Link>
          </AllowIf>
        </div>
      </header>
      <MailingsTabs />
      {error && <Notice notice={{ type: "error", text: error }} />}
      {loading && <p>Cargando envíos…</p>}
      {data?.dispatchEnabled === false && <p>El envío SMTP está pausado. Las campañas pendientes siguen en cola.</p>}
      {data?.items.length === 0 && <p>Aún no hay envíos en esta página.</p>}
      {!!data?.items.length && (
        <div className="clients-table-wrapper">
          <table className="clients-table">
            <thead><tr><th>Campaña</th><th>Programado para</th><th>Estado</th><th>Aceptados por SMTP</th></tr></thead>
            <tbody>
              {data.items.map((job) => (
                <tr key={job.jobId}>
                  <td><Link to={`/mailings/${job.jobId}`}>{job.campaignName}</Link><br />{job.subject}</td>
                  <td>{dateLabel(job.scheduledAt)}</td>
                  <td>{statusLabel(job)}</td>
                  <td>{job.sent} de {job.total}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <div className="mailing-actions" aria-label="Paginación de envíos">
        <button type="button" className="clients-button secondary" disabled={!page} onClick={() => setPage(page - 1)}>Anterior</button>
        <button type="button" className="clients-button secondary" disabled={!data?.hasMore} onClick={() => setPage(page + 1)}>Siguiente</button>
      </div>
    </section>
  );
}
