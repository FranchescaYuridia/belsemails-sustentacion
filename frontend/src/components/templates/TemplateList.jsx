import { useState } from "react";
import { Link } from "react-router";

import ConfirmModal from "../common/ConfirmModal";
import { useAsyncData } from "../../hooks/useAsyncData";
import {
  getTemplates,
  deleteTemplate
} from "../../services/templateService";
import ListToolbar from "../common/ListToolbar";
import "../../styles/TemplateList.css";
import AllowIf from "../auth/AllowIf";

function buildPreviewHtml(html) {
  if (!html?.trim()) {
    return "";
  }

  const documentHtml = new DOMParser().parseFromString(
    html,
    "text/html"
  );

  const blockElements = [
    ...documentHtml.querySelectorAll("[data-block-type]")
  ];

  const content =
    blockElements.length > 0
      ? blockElements
          .map((element) => element.outerHTML)
          .join("")
      : html;

  return `
    <!DOCTYPE html>
    <html lang="es">
      <head>
        <style>
          * {
            box-sizing: border-box;
          }

          html,
          body {
            min-height: 100%;
            margin: 0;
          }

         body {
  margin: 0;
  padding: 18px;
  overflow: hidden;
  background-color: #eeeeee;
  font-family: Arial, sans-serif;
}

.preview-paper {
  min-height: 600px;
  padding: 24px;
  border-radius: 6px;
  background-color: white;
  color: #333333;
  font-size: 15px;
  line-height: 1.5;
}

.preview-paper,
.preview-paper * {
  max-width: 100% !important;
  box-sizing: border-box;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.preview-paper h1 {
  font-size: 22px !important;
}

.preview-paper p {
  font-size: 15px !important;
}
        </style>
      </head>

      <body>
        <main class="preview-paper">
          ${content}
        </main>
      </body>
    </html>
  `;
}

function TemplateList() {
  const { data, error, loading, reload } = useAsyncData(getTemplates);
  const templates = data ?? [];

  // Aviso de acciones (por ejemplo, "Plantilla eliminada"). Los errores de carga vienen de "error".
  const [actionMessage, setActionMessage] = useState("");
  const [templateToDelete, setTemplateToDelete] =
    useState(null);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const message =
    actionMessage || error || (loading ? "Cargando plantillas..." : "");

  function handleDelete(template) {
    setTemplateToDelete(template);
  }

  async function confirmDelete() {
    if (!templateToDelete) {
      return;
    }

    try {
      await deleteTemplate(templateToDelete.templateId);
      setTemplateToDelete(null);

      reload();
      setActionMessage("Plantilla eliminada correctamente");
    } catch (deleteError) {
      setTemplateToDelete(null);
      setActionMessage(deleteError.message);
    }
  }

  const filteredTemplates = templates.filter((template) => {
  const searchText = search.trim().toLowerCase();

  const matchesSearch =
      template.templateName.toLowerCase().includes(searchText) ||
      (template.description ?? "")
        .toLowerCase()
        .includes(searchText);

    const matchesStatus =
      statusFilter === "ALL" ||
      template.status === statusFilter;

    return matchesSearch && matchesStatus;
  });

  return (
    <section className="template-list-section">
      {message && (
        <p className="template-message">{message}</p>
      )}

      {templates.length === 0 && !message && (
        <p>No existen plantillas registradas.</p>
      )}

      <ListToolbar
        search={search}
        onSearchChange={setSearch}
        status={statusFilter}
        onStatusChange={setStatusFilter}
      />

      {filteredTemplates.length === 0 &&
        templates.length > 0 && (
          <p className="template-message">
            No se encontraron plantillas con esos filtros.
          </p>
        )}

      <div className="template-grid">
        {filteredTemplates.map((template) => (
          <article
            className="template-card"
            key={template.templateId}
          >
            <h2>{template.templateName}</h2>

            <div className="template-preview">
              {template.htmlStructure?.trim() ? (
                <iframe
                  className="template-preview-frame"
                  title={`Vista previa de ${template.templateName}`}
                  srcDoc={buildPreviewHtml(template.htmlStructure)}
                  sandbox=""
                  loading="lazy"
                  tabIndex="-1"
                />
              ) : (
                <p className="template-preview-empty">
                  Esta plantilla todavía no tiene contenido
                </p>
              )}
            </div>

            <p className="template-description">
              {template.description || "Sin descripción"}
            </p>

            <p
              className={`template-status ${template.status.toLowerCase()}`}
            >
              {template.status === "READY"
                ? "Lista"
                : "Borrador"}
            </p>


              <div className="template-actions">
                <AllowIf permission="TEMPLATE_UPDATE">
                  <Link
                    className="edit-button"
                    to={`/templates/${template.templateId}/edit`}
                  >
                    ✎ Editar
                  </Link>
                </AllowIf>

                <AllowIf permission="TEMPLATE_DELETE">
                  <button
                    className="delete-button"
                    type="button"
                    onClick={() => handleDelete(template)}
                  >
                    🗑 Eliminar
                  </button>
                </AllowIf>
              </div>
          </article>
        ))}
      </div>
      
      <ConfirmModal
        isOpen={Boolean(templateToDelete)}
        message={`¿Estás segura de que deseas eliminar “${templateToDelete?.templateName}”?`}
        onCancel={() => setTemplateToDelete(null)}
        onConfirm={confirmDelete}
      />
    </section>
  );
}

export default TemplateList;