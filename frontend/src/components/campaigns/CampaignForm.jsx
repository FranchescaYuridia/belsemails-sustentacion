import { useEffect, useState } from "react";
import { Link } from "react-router";

import { getTemplates } from "../../services/templateService";
import { validateCampaign } from "../../utils/campaignValidation";
import { fillPreviewPlaceholders } from "../../utils/campaignPreview";
import "../../styles/CampaignForm.css";

function CampaignForm({
  initialData,
  onSubmit,
  submitLabel
}) {
  const [campaignName, setCampaignName] = useState(
    initialData?.campaignName ?? ""
  );

  const [subject, setSubject] = useState(
    initialData?.subject ?? ""
  );

  const [campaignContent, setCampaignContent] = useState(
    initialData?.campaignContent ?? ""
  );

  const [templateId, setTemplateId] = useState(
    initialData?.templateId ?? ""
  );

  const [templates, setTemplates] = useState([]);
  const [message, setMessage] = useState("");
  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    async function loadTemplates() {
      try {
        const data = await getTemplates();

        const readyTemplates = data.filter(
          (template) => template.status === "READY"
        );

        setTemplates(readyTemplates);
      } catch (error) {
        setMessage(error.message);
      }
    }

    loadTemplates();
  }, []);

  function clearError(field) {
  setErrors((currentErrors) => ({
    ...currentErrors,
    [field]: ""
  }));
}

  async function handleSubmit(event) {
    event.preventDefault();

    const validationErrors = validateCampaign({
      campaignName,
      subject,
      campaignContent,
      templateId
    });

    setErrors(validationErrors);

    if (Object.keys(validationErrors).length > 0) {
      setMessage("Revisa los campos marcados en rojo.");
      return;
    }

    const campaignRequest = {
      campaignName,
      subject,
      campaignContent,
      templateId: Number(templateId)
    };

    setIsSubmitting(true);

    try {
      await onSubmit(campaignRequest);
    } catch (error) {
      setMessage(error.message);
    } finally {
      setIsSubmitting(false);
    }
  }

  const selectedTemplate = templates.find(
    (template) =>
      template.templateId === Number(templateId)
  );

const previewHtml = selectedTemplate?.htmlStructure
    ? fillPreviewPlaceholders(selectedTemplate.htmlStructure, {
        campaignName,
        campaignContent
      })
    : "";

return (
  <form
    className="campaign-form"
    onSubmit={handleSubmit}
  >
    <header className="campaign-form-header">
      <h2>Datos de la campaña</h2>

      <div className="campaign-form-actions">
        <button type="submit" disabled={isSubmitting}>
          {submitLabel}
        </button>

        <Link to="/campaigns">
          Cancelar
        </Link>
      </div>
    </header>

    <div className="campaign-form-layout">
      <section className="campaign-fields-panel">
        <div className="campaign-field">
          <label htmlFor="campaignName">
            Nombre de la campaña
          </label>

          <input
            className={errors.campaignName ? "field-error" : ""}
            id="campaignName"
            type="text"
            value={campaignName}
            onChange={(event) => {
              setCampaignName(event.target.value);
              clearError("campaignName");
            }}
          />

          {errors.campaignName && (
            <p className="validation-message">
              {errors.campaignName}
            </p>
          )}
        </div>

          <div className="campaign-field">
            <label htmlFor="subject">
              Asunto del correo
            </label>

            <input
              className={errors.subject ? "field-error" : ""}
              id="subject"
              type="text"
              value={subject}
              onChange={(event) => {
                setSubject(event.target.value);
                clearError("subject");
              }}
            />

            {errors.subject && (
              <p className="validation-message">
                {errors.subject}
              </p>
            )}
          </div>

        <div className="campaign-field">
          <label htmlFor="templateId">
            Plantilla
          </label>

        <select
          className={errors.templateId ? "field-error" : ""}
          id="templateId"
          value={templateId}
          onChange={(event) => {
            setTemplateId(event.target.value);
            clearError("templateId");
          }}
        >
            <option value="">
              Selecciona una plantilla
            </option>

            {templates.map((template) => (
              <option
                key={template.templateId}
                value={template.templateId}
              >
                {template.templateName}
              </option>
            ))}
          </select>
          {errors.templateId && (
            <p className="validation-message">
              {errors.templateId}
            </p>
          )}
        </div>

        <div className="campaign-field campaign-content-field">
          <label htmlFor="campaignContent">
            Contenido de la campaña
          </label>

        <textarea
          className={errors.campaignContent ? "field-error" : ""}
          id="campaignContent"
          value={campaignContent}
          onChange={(event) => {
            setCampaignContent(event.target.value);
            clearError("campaignContent");
          }}
        />

        {errors.campaignContent && (
          <p className="validation-message">
            {errors.campaignContent}
          </p>
        )}
        </div>
      </section>

      <section className="campaign-preview">
        <h2>Vista previa</h2>

        {previewHtml ? (
          <iframe
            title="Vista previa de la campaña"
            srcDoc={previewHtml}
            sandbox=""
          />
        ) : (
          <p className="campaign-preview-empty">
            Selecciona una plantilla para ver la vista previa.
          </p>
        )}
      </section>
    </div>

    {message && (
      <div role="alert" className="campaign-message">
        {message}
      </div>
    )}
  </form>
);
}

export default CampaignForm;