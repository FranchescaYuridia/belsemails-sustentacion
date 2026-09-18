import { useEffect, useState } from "react";
import {
  getTemplates,
  updateTemplate,
  deleteTemplate
} from "../../services/templateService";

function TemplateList() {
  const [templates, setTemplates] = useState([]);
  const [selectedTemplate, setSelectedTemplate] = useState(null);
  const [message, setMessage] = useState("Cargando plantillas...");

  async function loadTemplates() {
    try {
      const data = await getTemplates();
      setTemplates(data);
      setMessage("");
    } catch (error) {
      setMessage(error.message);
    }
  }

  useEffect(() => {
    loadTemplates();
  }, []);

  function handleChange(event) {
    const { name, value } = event.target;

    setSelectedTemplate({
      ...selectedTemplate,
      [name]: value
    });
  }

  async function handleUpdate(event) {
    event.preventDefault();

    const confirmed = window.confirm(
      "¿Estás segura de guardar los cambios realizados?"
    );

    if (!confirmed) {
      return;
    }

    const templateRequest = {
      templateName: selectedTemplate.templateName,
      description: selectedTemplate.description,
      htmlStructure: selectedTemplate.htmlStructure,
      status: selectedTemplate.status
    };

    try {
      await updateTemplate(
        selectedTemplate.templateId,
        templateRequest
      );

      setMessage("Plantilla actualizada correctamente");
      setSelectedTemplate(null);
      await loadTemplates();
    } catch (error) {
      setMessage(error.message);
    }
  }

  async function handleDelete(template) {
  const confirmed = window.confirm(
    `¿Estás segura de eliminar la plantilla "${template.templateName}"?\n\nEsta acción no se puede deshacer.`
  );

  if (!confirmed) {
    return;
  }

  try {
    await deleteTemplate(template.templateId);
    setMessage("Plantilla eliminada correctamente");

    if (selectedTemplate?.templateId === template.templateId) {
      setSelectedTemplate(null);
    }

    await loadTemplates();
  } catch (error) {
    setMessage(error.message);
  }
}

  return (
    <section>
      <h2>Plantillas existentes</h2>

      {message && <p>{message}</p>}

      {templates.length === 0 && !message && (
        <p>No existen plantillas registradas.</p>
      )}

      {templates.map((template) => (
        <article key={template.templateId}>
          <h3>{template.templateName}</h3>
          <p>{template.description}</p>
          <p>Estado: {template.status}</p>

          <button
            type="button"
            onClick={() => setSelectedTemplate(template)}
          >
            Editar
          </button>

          <button
            type="button"
            onClick={() => handleDelete(template)}
           >
            Eliminar
            </button>
        </article>
      ))}

      {selectedTemplate && (
        <form onSubmit={handleUpdate}>
          <h2>Editar plantilla</h2>

          <div>
            <label htmlFor="edit-templateName">Nombre</label>

            <input
              id="edit-templateName"
              name="templateName"
              type="text"
              value={selectedTemplate.templateName}
              onChange={handleChange}
            />
          </div>

          <div>
            <label htmlFor="edit-description">
              Descripción
            </label>

            <textarea
              id="edit-description"
              name="description"
              value={selectedTemplate.description ?? ""}
              onChange={handleChange}
            />
          </div>

          <div>
            <label htmlFor="edit-htmlStructure">
              Estructura HTML
            </label>

            <textarea
              id="edit-htmlStructure"
              name="htmlStructure"
              value={selectedTemplate.htmlStructure}
              onChange={handleChange}
            />
          </div>

          <div>
            <label htmlFor="edit-status">Estado</label>

            <select
              id="edit-status"
              name="status"
              value={selectedTemplate.status}
              onChange={handleChange}
            >
              <option value="DRAFT">Borrador</option>
              <option value="READY">Lista</option>
            </select>
          </div>

          <button type="submit">
            Guardar cambios
          </button>

          <button
            type="button"
            onClick={() => setSelectedTemplate(null)}
          >
            Cancelar
          </button>
        </form>
      )}
    </section>
  );
}

export default TemplateList;