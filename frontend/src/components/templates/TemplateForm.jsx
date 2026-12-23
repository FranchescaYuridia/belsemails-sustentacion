import { useEffect,useState } from "react";
import TemplateEditor from "./TemplateEditor";
import { validateTemplate } from "../../utils/templateValidation";
import "../../styles/TemplateForm.css";
import { Link } from "react-router";


function TemplateForm({
  initialData,
  onSubmit,
  submitLabel
}) {
  const [templateName, setTemplateName] = useState(
    initialData?.templateName ?? ""
  );

  const [description, setDescription] = useState(
    initialData?.description ?? ""
  );

  const [htmlStructure, setHtmlStructure] = useState(
    initialData?.htmlStructure ?? ""
  );

  const [status, setStatus] = useState(
    initialData?.status ?? "DRAFT"
  );

  const [message, setMessage] = useState("");
  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
  if (!message) return;

  const timer = setTimeout(() => {
    setMessage("");
  }, 3500);

  return () => clearTimeout(timer);
}, [message]);


  function handleHtmlChange(newHtml) {
    setHtmlStructure(newHtml);

    setErrors((currentErrors) => {
      if (Object.keys(currentErrors).length === 0) {
        return currentErrors;
      }

      return validateTemplate({
        templateName,
        htmlStructure: newHtml,
        status
      });
    });
  }

  async function handleSubmit(event) {
    event.preventDefault();

    const validationErrors = validateTemplate({
      templateName,
      htmlStructure,
      status
    });

    setErrors(validationErrors);

    if (Object.keys(validationErrors).length > 0) {
      setMessage(
        "No se pudo guardar: revisa los campos marcados."
      );
      return;
    }

    const templateRequest = {
      templateName,
      description,
      htmlStructure,
      status
    };

    const confirmed = window.confirm(
      "¿Estás segura de guardar esta plantilla?"
    );

    if (!confirmed) {
      return;
    }

    setIsSubmitting(true);

    try {
      await onSubmit(templateRequest);
      setMessage("Plantilla guardada correctamente");
    } catch (error) {
      setMessage(error.message);
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
<form
  className="template-form"
  onSubmit={handleSubmit}
>
  <div className="template-form-top">
    <div className="template-name-field">
      <label htmlFor="templateName">Nombre</label>

      <input
        className={errors.templateName ? "field-error" : ""}
        id="templateName"
        type="text"
        value={templateName}
        onChange={(event) => {
          setTemplateName(event.target.value);

          setErrors((currentErrors) => ({
            ...currentErrors,
            templateName: undefined
          }));
        }}
      />
      {errors.templateName && (
      <p className="validation-message">
        {errors.templateName}
      </p>
      )}
    </div>

    <div className="template-status-field">
      <label htmlFor="status">Estado</label>

      <select
        id="status"
        value={status}
        onChange={(event) =>
          setStatus(event.target.value)
        }
      >
        <option value="DRAFT">Borrador</option>
        <option value="READY">Lista</option>
      </select>
    </div>

    <div className="template-form-actions">
      <button
        className="template-submit-button"
        type="submit"
        disabled={isSubmitting}
      >
        {submitLabel}
      </button>

      <Link
        className="template-cancel-button"
        to="/templates"
      >
        Cancelar
      </Link>
    </div>
  </div>

  <div className="template-description-field">
    <label htmlFor="description">
      Descripción (opcional)
    </label>

    <textarea
      id="description"
      value={description}
      onChange={(event) =>
        setDescription(event.target.value)
      }
    />
  </div>

  <div className="template-editor-field">
    <label>Contenido de la plantilla</label>

    <TemplateEditor
      initialHtml={htmlStructure}
      onChange={handleHtmlChange}
      contentError={errors.htmlStructure}
      variableError={errors.variables}
      campaignTitleError={errors.campaignTitle}
      campaignContentError={errors.campaignContent}
    />
  </div>

  {message && (
  <div className="template-toast" role="alert">
    {message}
  </div>
)}
</form>
  );
}

export default TemplateForm;