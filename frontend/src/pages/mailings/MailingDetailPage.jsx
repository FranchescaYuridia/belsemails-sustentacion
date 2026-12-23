import { useCallback, useState } from "react";
import { Link, useParams } from "react-router";
import AllowIf from "../../components/auth/AllowIf";
import Notice from "../../components/common/Notice";
import { useAsyncData } from "../../hooks/useAsyncData";
import { cancelMailing, getMailing, getMailingRecipients } from "../../services/mailingService";
import { dateLabel, deliveryLabels, statusLabel } from "./mailingLabels";
import "../../styles/Clients.css";
import "../../styles/Mailings.css";

export default function MailingDetailPage() {
  const { jobId } = useParams();
  const [page, setPage] = useState(0);
  const [notice, setNotice] = useState(null);
  const [cancelling, setCancelling] = useState(false);
  const loader = useCallback(async () => {
    const [job, recipients] = await Promise.all([getMailing(jobId), getMailingRecipients(jobId, page)]);
    return { job, recipients };
  }, [jobId, page]);
  const { data, error, loading, reload } = useAsyncData(loader);
  const job = data?.job;
  const recipients = data?.recipients;

  async function cancel() {
    if (!window.confirm("¿Cancelar los correos de este envío que aún están pendientes?")) return;

    setCancelling(true);
    try {
      const { count } = await cancelMailing(jobId);
      setNotice({ type: "success", text: `Correos cancelados: ${count}.` });
      reload();
    } catch (cancelError) {
      setNotice({ type: "error", text: cancelError.message });
    } finally {
      setCancelling(false);
    }
  }

  return (
    <section className="clients-page">
      <Link to="/mailings">Volver a envíos</Link>
      <header className="mailing-header">
        <h1 className="templates-title">{job?.campaignName ?? "Detalle del envío"}</h1>
        <div className="mailing-actions">
          <button type="button" className="clients-button secondary" onClick={reload}>Actualizar</button>
          {!!job?.pending && (
            <AllowIf permission="MAILING_SEND">
              <button type="button" className="clients-button secondary" disabled={cancelling} onClick={cancel}>
                Cancelar pendientes
              </button>
            </AllowIf>
          )}
        </div>
      </header>
      {loading && <p>Cargando el envío…</p>}
      <Notice notice={error ? { type: "error", text: error } : notice} />
      {job && (
        <>
          <p><strong>{job.subject}</strong> · {statusLabel(job)} · {dateLabel(job.scheduledAt)}</p>
          <div className="clients-summary">
            {Object.entries(deliveryLabels).map(([status, label]) => (
              <div key={status}>
                <strong>{job[status.toLowerCase()]}</strong><span>{label}</span>
              </div>
            ))}
          </div>
          <div className="clients-table-wrapper">
            <table className="clients-table">
              <thead><tr><th>Contacto</th><th>Estado</th><th>Intentos</th><th>Resultado</th><th>Fecha</th></tr></thead>
              <tbody>
                {recipients?.items.map((recipient) => (
                  <tr key={recipient.contactId}>
                    <td><strong>{recipient.name}</strong><br />{recipient.email}</td>
                    <td>{deliveryLabels[recipient.status]}</td>
                    <td>{recipient.attempts}</td>
                    <td>{recipient.reason ?? "—"}</td>
                    <td>{dateLabel(recipient.finishedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="mailing-actions" aria-label="Paginación de destinatarios">
            <button type="button" className="clients-button secondary" disabled={!page} onClick={() => setPage(page - 1)}>Anterior</button>
            <button type="button" className="clients-button secondary" disabled={!recipients?.hasMore} onClick={() => setPage(page + 1)}>Siguiente</button>
          </div>
        </>
      )}
    </section>
  );
}
