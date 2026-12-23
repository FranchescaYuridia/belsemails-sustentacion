import { useContext, useEffect, useState } from "react";

import AllowIf from "../../components/auth/AllowIf";
import { AuthContext } from "../../context/AuthContext";
import ScheduleMailingForm from "../../components/mailings/ScheduleMailingForm";
import "../../styles/Mailings.css";
import MailingsTabs from "../../components/mailings/MailingsTabs";
import TagChips from "../../components/clients/TagChips";
import TagPicker from "../../components/clients/TagPicker";
import Notice from "../../components/common/Notice";
import { useAsyncData } from "../../hooks/useAsyncData";
import { getSalesAdvisors, getTags, previewRecipients } from "../../services/clientService";
import { CLIENT_KIND_LABELS, companyLabel, segmentTags } from "../../utils/clientLabels";
import "../../styles/Clients.css";

function RecipientsPage() {
  const { hasPermission } = useContext(AuthContext);
  const { data, error, loading } = useAsyncData(getTags);
  const { data: advisorData } = useAsyncData(getSalesAdvisors);
  const tags = data ?? [];
  const advisors = advisorData ?? [];
  const canChooseAdvisor = hasPermission("CLIENT_READ");

  const [selectedTagIds, setSelectedTagIds] = useState([]);
  const [mode, setMode] = useState("ANY");
  const [clientKind, setClientKind] = useState("");
  const [advisorId, setAdvisorId] = useState("");
  const [result, setResult] = useState(null);
  const [notice, setNotice] = useState(null);
  const [isCalculating, setIsCalculating] = useState(true);

  function toggleTag(tagId) {
    setSelectedTagIds((current) =>
      current.includes(tagId)
        ? current.filter((id) => id !== tagId)
        : [...current, tagId]
    );
  }

  useEffect(() => {
    let cancelled = false;
    setIsCalculating(true);

    previewRecipients({
      tagIds: selectedTagIds,
      mode,
      clientKind,
      salesAdvisorId: canChooseAdvisor && advisorId ? advisorId : ""
    })
      .then((next) => {
        if (!cancelled) {
          setResult(next);
          setNotice(null);
        }
      })
      .catch((calculateError) => {
        if (!cancelled) {
          setResult(null);
          setNotice({ type: "error", text: calculateError.message });
        }
      })
      .finally(() => {
        if (!cancelled) {
          setIsCalculating(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [selectedTagIds, mode, clientKind, advisorId, canChooseAdvisor]);

  const recipients = result?.recipients ?? [];
  const filter = {
    tagIds: selectedTagIds,
    mode,
    clientKind: clientKind || null,
    salesAdvisorId: canChooseAdvisor && advisorId ? Number(advisorId) : null
  };

  return (
    <section className="clients-page">
      <h1 className="templates-title">Envíos</h1>
      <MailingsTabs />

      {error && <Notice notice={{ type: "error", text: error }} />}
      <Notice notice={notice} />

      <div className="mailing-compose">
        <fieldset className="clients-form" aria-label="Filtros de destinatarios">
          <div className="clients-field">
            <span className="clients-label">Sector o interés</span>
            {loading ? (
              <p className="clients-muted">Cargando etiquetas...</p>
            ) : (
              <TagPicker
                tags={tags}
                selectedIds={selectedTagIds}
                onToggle={toggleTag}
              />
            )}
          </div>

          <div className="clients-form-grid">
            <div className="clients-field">
              <label htmlFor="recipient-mode">Combinar etiquetas</label>
              <select
                id="recipient-mode"
                value={mode}
                onChange={(event) => setMode(event.target.value)}
              >
                <option value="ANY">Con alguna de las etiquetas</option>
                <option value="ALL">Con todas las etiquetas</option>
              </select>
            </div>

            {canChooseAdvisor && (
              <div className="clients-field">
                <label htmlFor="recipient-advisor">Asesor</label>
                <select
                  id="recipient-advisor"
                  value={advisorId}
                  onChange={(event) => setAdvisorId(event.target.value)}
                >
                  <option value="">Todas las carteras</option>
                  {advisors.map((advisor) => (
                    <option key={advisor.salesAdvisorId} value={advisor.salesAdvisorId}>
                      {advisor.userName}
                    </option>
                  ))}
                </select>
              </div>
            )}

            <div className="clients-field">
              <label htmlFor="recipient-kind">Tipo de cliente</label>
              <select
                id="recipient-kind"
                value={clientKind}
                onChange={(event) => setClientKind(event.target.value)}
              >
                <option value="">Empresas y contactos individuales</option>
                <option value="COMPANY">Solo empresas</option>
                <option value="INDIVIDUAL">Solo contactos individuales</option>
              </select>
            </div>
          </div>
        </fieldset>

        <AllowIf permission="MAILING_SEND">
          <AllowIf permission="CAMPAIGN_READ">
            <ScheduleMailingForm filter={filter} recipients={recipients} />
          </AllowIf>
        </AllowIf>
      </div>

      {isCalculating && !result && (
        <p className="clients-muted">Cargando destinatarios...</p>
      )}

      {result && recipients.length === 0 && (
        <p className="clients-muted">Ningún contacto cumple esta selección.</p>
      )}

      {recipients.length > 0 && (
        <div className="clients-table-wrapper">
          <table className="clients-table">
            <thead>
              <tr>
                <th>Contacto</th>
                <th>Tipo de cliente</th>
                <th>Empresa</th>
                <th>Segmentación</th>
                {canChooseAdvisor && <th>Asesor</th>}
              </tr>
            </thead>
            <tbody>
              {recipients.map((contact) => (
                <tr key={contact.contactId}>
                  <td>
                    <strong>{contact.contactName}</strong>
                    <br />
                    <span className="clients-muted">{contact.contactEmail}</span>
                  </td>
                  <td>{CLIENT_KIND_LABELS[contact.clientKind]}</td>
                  <td>{companyLabel(contact.companyName)}</td>
                  <td>
                    <TagChips tags={segmentTags(contact)} />
                  </td>
                  {canChooseAdvisor && <td>{contact.salesAdvisorName}</td>}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default RecipientsPage;
