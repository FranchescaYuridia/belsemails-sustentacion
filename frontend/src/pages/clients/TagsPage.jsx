import { useState } from "react";

import AllowIf from "../../components/auth/AllowIf";
import ClientsTabs from "../../components/clients/ClientsTabs";
import ConfirmModal from "../../components/common/ConfirmModal";
import Notice from "../../components/common/Notice";
import { useAsyncData } from "../../hooks/useAsyncData";
import {
  createTag,
  deleteTag,
  getTags,
  updateTag
} from "../../services/clientService";
import { validateTagName } from "../../utils/clientValidation";
import "../../styles/Clients.css";

function TagsPage() {
  const { data, error, loading, reload } = useAsyncData(getTags);
  const tags = data ?? [];

  const [newTagName, setNewTagName] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [editingName, setEditingName] = useState("");
  const [tagToDelete, setTagToDelete] = useState(null);
  const [notice, setNotice] = useState(null);

  async function handleCreate(event) {
    event.preventDefault();

    const problem = validateTagName(newTagName);
    if (problem) {
      setNotice({ type: "error", text: problem });
      return;
    }

    try {
      await createTag(newTagName.trim());
      setNewTagName("");
      setNotice({ type: "success", text: "Etiqueta creada." });
      reload();
    } catch (createError) {
      setNotice({ type: "error", text: createError.message });
    }
  }

  async function handleRename(tagId) {
    const problem = validateTagName(editingName);
    if (problem) {
      setNotice({ type: "error", text: problem });
      return;
    }

    try {
      await updateTag(tagId, editingName.trim());
      setEditingId(null);
      setNotice({ type: "success", text: "Etiqueta actualizada." });
      reload();
    } catch (updateError) {
      setNotice({ type: "error", text: updateError.message });
    }
  }

  async function confirmDelete() {
    try {
      await deleteTag(tagToDelete.tagId);
      setNotice({ type: "success", text: "Etiqueta eliminada." });
      reload();
    } catch (deleteError) {
      setNotice({ type: "error", text: deleteError.message });
    } finally {
      setTagToDelete(null);
    }
  }

  return (
    <section className="clients-page">
      <h1 className="templates-title">Clientes</h1>
      <ClientsTabs />

      <p className="clients-help">
        Las etiquetas segmentan clientes: el sector (salud, escolar,
        tecnología, belleza) o lo que más piden (kits de bienvenida, kit de
        tecnología). Sirven para empresas y para contactos individuales.
      </p>

      <Notice notice={notice} />
      {error && <Notice notice={{ type: "error", text: error }} />}

      <AllowIf permission="CLIENT_READ">
        <form className="clients-inline-form" onSubmit={handleCreate}>
          <input
            type="text"
            aria-label="Nombre de la nueva etiqueta"
            placeholder="Nueva etiqueta"
            maxLength={100}
            value={newTagName}
            onChange={(event) => setNewTagName(event.target.value)}
          />
          <button className="clients-button" type="submit">
            + Agregar
          </button>
        </form>
      </AllowIf>

      {loading && <p className="clients-muted">Cargando etiquetas...</p>}

      {!loading && !error && tags.length === 0 && (
        <p className="clients-muted">Todavía no hay etiquetas.</p>
      )}

      {tags.length > 0 && (
        <div className="clients-table-wrapper">
          <table className="clients-table">
            <thead>
              <tr>
                <th>Etiqueta</th>
                <th>Empresas</th>
                <th>Contactos</th>
                <th aria-label="Acciones" />
              </tr>
            </thead>
            <tbody>
              {tags.map((tag) => (
                <tr key={tag.tagId}>
                  <td>
                    {editingId === tag.tagId ? (
                      <input
                        type="text"
                        aria-label="Nuevo nombre de la etiqueta"
                        maxLength={100}
                        value={editingName}
                        onChange={(event) =>
                          setEditingName(event.target.value)
                        }
                      />
                    ) : (
                      <span className="tag-chip">{tag.tagName}</span>
                    )}
                  </td>
                  <td>{tag.companyCount}</td>
                  <td>{tag.contactCount}</td>
                  <td className="clients-actions">
                    {editingId === tag.tagId ? (
                      <>
                        <button
                          className="edit-button"
                          type="button"
                          onClick={() => handleRename(tag.tagId)}
                        >
                          Guardar
                        </button>
                        <button
                          className="clients-button-secondary clients-button-small"
                          type="button"
                          onClick={() => setEditingId(null)}
                        >
                          Cancelar
                        </button>
                      </>
                    ) : (
                      <>
                        <AllowIf permission="CLIENT_READ">
                          <button
                            className="edit-button"
                            type="button"
                            onClick={() => {
                              setNotice(null);
                              setEditingId(tag.tagId);
                              setEditingName(tag.tagName);
                            }}
                          >
                            ✎ Renombrar
                          </button>
                        </AllowIf>
                        <AllowIf permission="CLIENT_READ">
                          <button
                            className="delete-button"
                            type="button"
                            onClick={() => setTagToDelete(tag)}
                          >
                            🗑 Eliminar
                          </button>
                        </AllowIf>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <ConfirmModal
        isOpen={Boolean(tagToDelete)}
        message={`¿Estás segura de que deseas eliminar la etiqueta “${tagToDelete?.tagName}”?`}
        onCancel={() => setTagToDelete(null)}
        onConfirm={confirmDelete}
      />
    </section>
  );
}

export default TagsPage;
