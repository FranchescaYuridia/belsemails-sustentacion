import { useState } from "react";
import TagPicker from "./TagPicker";
import { validateCompany } from "../../utils/clientValidation";

function CompanyForm({ initialData, tags, onSubmit, onCancel }) {
  const [ruc, setRuc] = useState(initialData?.ruc ?? "");
  const [companyName, setCompanyName] = useState(
    initialData?.companyName ?? ""
  );
  const [tagIds, setTagIds] = useState(
    () => initialData?.tags?.map((tag) => tag.tagId) ?? []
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

    const validationErrors = validateCompany({ ruc, companyName });
    setErrors(validationErrors);

    if (Object.keys(validationErrors).length > 0) {
      return;
    }

    setIsSubmitting(true);

    try {
      await onSubmit({
        ruc: ruc.trim(),
        companyName: companyName.trim(),
        tagIds
      });
    } catch (error) {
      setMessage(error.message);
      setIsSubmitting(false);
    }
  }

  return (
    <form className="clients-form" onSubmit={handleSubmit} noValidate>
      <h2>{initialData ? "Editar empresa" : "Nueva empresa"}</h2>

      <div className="clients-form-grid">
        <div className="clients-field">
          <label htmlFor="company-ruc">RUC</label>
          <input
            id="company-ruc"
            className={errors.ruc ? "field-error" : ""}
            type="text"
            inputMode="numeric"
            maxLength={11}
            value={ruc}
            onChange={(event) => setRuc(event.target.value)}
          />
          {errors.ruc && (
            <p className="validation-message">{errors.ruc}</p>
          )}
        </div>

        <div className="clients-field">
          <label htmlFor="company-name">Nombre de la empresa</label>
          <input
            id="company-name"
            className={errors.companyName ? "field-error" : ""}
            type="text"
            maxLength={200}
            value={companyName}
            onChange={(event) => setCompanyName(event.target.value)}
          />
          {errors.companyName && (
            <p className="validation-message">{errors.companyName}</p>
          )}
        </div>
      </div>

      <div className="clients-field">
        <span className="clients-label">Sector</span>
        <p className="clients-muted">
          El sector de la empresa. Sus contactos también entran en ese segmento.
        </p>
        <TagPicker
          tags={tags}
          selectedIds={tagIds}
          onToggle={toggleTag}
        />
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

export default CompanyForm;
