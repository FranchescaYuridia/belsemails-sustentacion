import { useRef, useState } from "react";
import { useNavigate } from "react-router";
import { useAsyncData } from "../../hooks/useAsyncData";
import { getCampaigns } from "../../services/campaignService";
import { scheduleMailing } from "../../services/mailingService";
import Notice from "../common/Notice";

export default function ScheduleMailingForm({ filter, recipients }) {
  const navigate = useNavigate();
  const { data: campaigns, loading, error } = useAsyncData(getCampaigns);
  const [campaignId, setCampaignId] = useState("");
  const [timing, setTiming] = useState("now");
  const [date, setDate] = useState("");
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState(null);
  const request = useRef(null);
  const timeZone = Intl.DateTimeFormat().resolvedOptions().timeZone;

  async function submit(event) {
    event.preventDefault();
    if (busy) return;

    const scheduledDate = timing === "later" ? new Date(date) : null;
    if (scheduledDate && !(scheduledDate.getTime() > Date.now())) {
      setNotice({ type: "error", text: "Elige una fecha y hora futuras." });
      return;
    }

    const body = {
      ...filter,
      campaignId: Number(campaignId),
      contactIds: recipients.map(({ contactId }) => contactId),
      scheduledAt: scheduledDate?.toISOString() ?? null
    };
    const signature = JSON.stringify(body);
    if (request.current?.signature !== signature) {
      request.current = { signature, id: crypto.randomUUID() };
    }

    setBusy(true);
    setNotice(null);
    try {
      const { jobId } = await scheduleMailing({ ...body, requestId: request.current.id });
      navigate(`/mailings/${jobId}`);
    } catch (submitError) {
      setNotice({ type: "error", text: submitError.message });
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="clients-form mailing-send" onSubmit={submit}>
      <h2>Enviar campaña</h2>
      <Notice notice={notice ?? (error ? { type: "error", text: error } : null)} />
      <fieldset className="mailing-fields" disabled={busy || loading}>
        <div className="clients-form-grid">
          <div className="clients-field">
            <label htmlFor="mailing-campaign">Campaña</label>
            <select id="mailing-campaign" value={campaignId} required onChange={(e) => setCampaignId(e.target.value)}>
              <option value="">{loading ? "Cargando campañas…" : "Selecciona una campaña"}</option>
              {campaigns?.map((campaign) => (
                <option key={campaign.campaignId} value={campaign.campaignId}>
                  {campaign.campaignName} · {campaign.subject}
                </option>
              ))}
            </select>
          </div>
          <div className="clients-field">
            <label htmlFor="mailing-timing">Cuándo enviar</label>
            <select id="mailing-timing" value={timing} onChange={(e) => setTiming(e.target.value)}>
              <option value="now">Ahora, en cuanto haya cupo</option>
              <option value="later">Programar fecha y hora</option>
            </select>
          </div>
          {timing === "later" && (
            <div className="clients-field">
              <label htmlFor="mailing-date">Fecha y hora ({timeZone})</label>
              <input id="mailing-date" type="datetime-local" value={date} required onChange={(e) => setDate(e.target.value)} />
            </div>
          )}
        </div>
        {campaigns?.length === 0 && <p>Crea una campaña para poder enviar correos.</p>}
        <div className="clients-form-actions">
          <button className="clients-button" disabled={!campaigns?.length || recipients.length === 0}>
            {busy ? "Registrando…" : timing === "later" ? "Programar envío" : "Enviar ahora"}
          </button>
        </div>
      </fieldset>
    </form>
  );
}
