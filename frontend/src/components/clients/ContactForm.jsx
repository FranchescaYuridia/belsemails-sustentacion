import { useState } from "react";
import TagPicker from "./TagPicker";
import { validateContact } from "../../utils/clientValidation";
import { CLIENT_KIND_LABELS, CONTACT_TYPE_LABELS } from "../../utils/clientLabels";

function ContactForm({
  initialData,
  companies,
  advisors,
  tags,
  onSubmit,
  onCancel,
  lockAdvisor = false
}) {
  const [contactName, setContactName] = useState(
    initialData?.contactName ?? ""
  );
  const [contactEmail, setContactEmail] = useState(
    initialData?.contactEmail ?? ""
  );
  const [clientKind, setClientKind] = useState(
    initialData?.clientKind ?? "INDIVIDUAL"
  );
  const [contactType, setContactType] = useState(
    initialData?.contactType ?? "COMMERCIAL"
  );
  const [companyId, setCompanyId] = useState(
    initialData?.companyId ?? ""
  );
  const [salesAdvisorId, setSalesAdvisorId] = useState(
    initialData?.salesAdvisorId ?? ""
  );
  const [tagIds, setTagIds] = useState(
    () => initialData?.tags?.map((tag) => tag.tagId) ?? []
  );
  const [acceptsEmails, setAcceptsEmails] = useState(
    initialData?.acceptsEmails ?? true
  );
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  function toggleTag(tagId) {
    setTagIds((current) =>
      current.includes(tagId)
        ? current.filter((id) => id !== tagId)
        : [...current, tagId]
    );
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage("");

    const validationErrors = validateContact({
      contactName,
      contactEmail,
      contactType,
      clientKind,
      companyId,
      salesAdvisorId
    });
    setErrors(validationErrors);

    if (Object.keys(validationErrors).length > 0) {
      return;
    }

    setIsSubmitting(true);

    try {
      await onSubmit({
        contactName: contactName.trim(),
        contactEmail: contactEmail.trim(),
        contactType,
        clientKind,
        acceptsEmails: initialData?.acceptsEmails === acceptsEmails ? undefined : acceptsEmails,
        companyId: companyId ? Number(companyId) : null,
        salesAdvisorId: Number(salesAdvisorId),
        tagIds
      });
    } catch (error) {
      setMessage(error.message);
      setIsSubmitting(false);
    }
  }

  return (
    <form className="clients-form" onSubmit={handleSubmit} noValidate>
      <h2>{initialData?.contactId ? "Editar contacto" : "Nuevo contacto"}</h2>

      <div className="clients-form-grid">
        <div className="clients-field">
          <label htmlFor="contact-name">Nombre</label>
          <input
            id="contact-name"
            className={errors.contactName ? "field-error" : ""}
            type="text"
            maxLength={200}
            value={contactName}
            onChange={(event) => setContactName(event.target.value)}
          />
          {errors.contactName && (
            <p className="validation-message">{errors.contactName}</p>
          )}
        </div>

        <div className="clients-field">
          <label htmlFor="contact-email">Correo electrónico</label>
          <input
            id="contact-email"
            className={errors.contactEmail ? "field-error" : ""}
            type="email"
            maxLength={100}
            value={contactEmail}
            onChange={(event) => setContactEmail(event.target.value)}
          />
          {errors.contactEmail && (
            <p className="validation-message">{errors.contactEmail}</p>
          )}
        </div>

        <div className="clients-field">
          <label htmlFor="contact-kind">Tipo de cliente</label>
          <select
            id="contact-kind"
            className={errors.clientKind ? "field-error" : ""}
            value={clientKind}
            onChange={(event) => setClientKind(event.target.value)}
          >
            {Object.entries(CLIENT_KIND_LABELS).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
          {errors.clientKind && (
            <p className="validation-message">{errors.clientKind}</p>
          )}
        </div>

        <div className="clients-field">
          <label htmlFor="contact-company">
            {clientKind === "COMPANY" ? "Empresa" : "Empresa (opcional)"}
          </label>
          <select
            id="contact-company"
            className={errors.companyId ? "field-error" : ""}
            value={companyId}
            onChange={(event) => setCompanyId(event.target.value)}
          >
            <option value="">
              {clientKind === "COMPANY" ? "Selecciona una empresa" : "Sin empresa"}
            </option>
            {companies.map((company) => (
              <option key={company.companyId} value={company.companyId}>
                {company.companyName}
              </option>
            ))}
          </select>
          {errors.companyId && (
            <p className="validation-message">{errors.companyId}</p>
          )}
        </div>

        <div className="clients-field">
          <label htmlFor="contact-advisor">Asesor comercial</label>
          <select
            id="contact-advisor"
            className={errors.salesAdvisorId ? "field-error" : ""}
            value={salesAdvisorId}
            disabled={lockAdvisor}
            onChange={(event) => setSalesAdvisorId(event.target.value)}
          >
            <option value="">Selecciona un asesor</option>
            {advisors.map((advisor) => (
              <option
                key={advisor.salesAdvisorId}
                value={advisor.salesAdvisorId}
              >
                {advisor.userName}
              </option>
            ))}
          </select>
          {errors.salesAdvisorId && (
            <p className="validation-message">{errors.salesAdvisorId}</p>
          )}
          {advisors.length === 0 && (
            <p className="clients-muted">
              No hay asesores comerciales registrados. Hace falta al menos
              uno para guardar contactos.
            </p>
          )}
        </div>

        <div className="clients-field">
          <label htmlFor="contact-type">Uso del correo</label>
          <select
            id="contact-type"
            className={errors.contactType ? "field-error" : ""}
            value={contactType}
            onChange={(event) => setContactType(event.target.value)}
          >
            {Object.entries(CONTACT_TYPE_LABELS).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </div>

        <div className="clients-field clients-checkbox-field">
          <label htmlFor="contact-accepts">
            <input
              id="contact-accepts"
              type="checkbox"
              checked={acceptsEmails}
              onChange={(event) => setAcceptsEmails(event.target.checked)}
            />
            Acepta recibir correos
          </label>
        </div>
      </div>

      <div className="clients-field">
        <span className="clients-label">Sector o lo que más pide</span>
        <p className="clients-muted">
          Por ejemplo salud, escolar o kits de tecnología. Si pertenece a una
          empresa, también cuenta el sector de esa empresa.
        </p>
        <TagPicker tags={tags} selectedIds={tagIds} onToggle={toggleTag} />
      </div>

      {message && (
        <p className="notice notice-error" role="alert">
          {message}
        </p>
      )}

      <div className="clients-form-actions">
        <button
          className="clients-button"
          type="submit"
          disabled={isSubmitting}
        >
          {isSubmitting ? "Guardando..." : "Guardar"}
        </button>
        <button
          className="clients-button clients-button-secondary"
          type="button"
          onClick={onCancel}
          disabled={isSubmitting}
        >
          Cancelar
        </button>
      </div>
    </form>
  );
}

export default ContactForm;
