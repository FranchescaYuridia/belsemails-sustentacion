import { useContext, useEffect, useState } from "react";
import { useSearchParams } from "react-router";

import ContactForm from "../../components/clients/ContactForm";
import TagChips from "../../components/clients/TagChips";
import ConfirmModal from "../../components/common/ConfirmModal";
import Notice from "../../components/common/Notice";
import { AuthContext } from "../../context/AuthContext";
import { useAsyncData } from "../../hooks/useAsyncData";
import {
  createContact,
  deleteContact,
  getCompanies,
  getPortfolio,
  getSalesAdvisors,
  getTags,
  updateContact
} from "../../services/clientService";
import { CLIENT_KIND_LABELS, companyLabel, segmentTags } from "../../utils/clientLabels";
import "../../styles/Clients.css";

const loadPageData = () =>
  Promise.all([getPortfolio(), getCompanies(), getSalesAdvisors(), getTags()]);

export default function PortfolioPage() {
  const { email } = useContext(AuthContext);
  const { data, error, loading, reload } = useAsyncData(loadPageData);
  const [contacts, companies, advisors, tags] = data ?? [[], [], [], []];
  const [editing, setEditing] = useState(null);
  const [contactToDelete, setContactToDelete] = useState(null);
  const [notice, setNotice] = useState(null);
  const [params, setParams] = useSearchParams();

  useEffect(() => {
    if (params.get("registrar") === "1") {
      setEditing("new");
      setParams({}, { replace: true });
    }
  }, [params, setParams]);

  const ownAdvisor = advisors.find(
    (advisor) => advisor.commercialEmail?.toLowerCase() === email?.toLowerCase()
  );

  async function handleSave(contactRequest) {
    if (editing === "new") {
      await createContact(contactRequest);
      setNotice({ type: "success", text: "Contacto creado en tu cartera." });
    } else {
      await updateContact(editing.contactId, contactRequest);
      setNotice({ type: "success", text: "Contacto actualizado." });
    }
    setEditing(null);
    reload();
  }

  async function confirmDelete() {
    try {
      await deleteContact(contactToDelete.contactId);
      setNotice({ type: "success", text: "Contacto eliminado." });
      reload();
    } catch (deleteError) {
      setNotice({ type: "error", text: deleteError.message });
    } finally {
      setContactToDelete(null);
    }
  }

  return (
    <section className="clients-page">
      <h1 className="templates-title">Contactos</h1>
      <p className="clients-help">
        Tu cartera: empresas o personas asignadas a tu usuario.
      </p>
      <Notice notice={notice} />
      {error && <Notice notice={{ type: "error", text: error }} />}

      {editing ? (
        <ContactForm
          key={editing === "new" ? `new-${ownAdvisor?.salesAdvisorId ?? ""}` : editing.contactId}
          initialData={
            editing === "new"
              ? { salesAdvisorId: ownAdvisor?.salesAdvisorId ?? "" }
              : editing
          }
          companies={companies}
          advisors={advisors}
          tags={tags}
          lockAdvisor
          onSubmit={handleSave}
          onCancel={() => setEditing(null)}
        />
      ) : (
        <>
          <div className="clients-toolbar">
            <button
              className="clients-button"
              type="button"
              onClick={() => {
                setNotice(null);
                setEditing("new");
              }}
            >
              + Nuevo contacto
            </button>
          </div>

          {loading && <p>Cargando contactos…</p>}
          {!loading && contacts.length === 0 && <p>Aún no tienes contactos asignados.</p>}
          {contacts.length > 0 && (
            <div className="clients-table-wrapper">
              <table className="clients-table">
                <thead>
                  <tr>
                    <th>Contacto</th>
                    <th>Tipo de cliente</th>
                    <th>Empresa</th>
                    <th>Segmentación</th>
                    <th>Recibe correos</th>
                    <th aria-label="Acciones" />
                  </tr>
                </thead>
                <tbody>
                  {contacts.map((contact) => (
                    <tr key={contact.contactId}>
                      <td>
                        <strong>{contact.contactName}</strong>
                        <br />
                        {contact.contactEmail}
                      </td>
                      <td>{CLIENT_KIND_LABELS[contact.clientKind]}</td>
                      <td>{companyLabel(contact.companyName)}</td>
                      <td>
                        <TagChips tags={segmentTags(contact)} />
                      </td>
                      <td>{contact.acceptsEmails ? "Sí" : "No"}</td>
                      <td className="clients-actions">
                        <button
                          className="edit-button"
                          type="button"
                          onClick={() => {
                            setNotice(null);
                            setEditing(contact);
                          }}
                        >
                          ✎ Editar
                        </button>
                        <button
                          className="delete-button"
                          type="button"
                          onClick={() => setContactToDelete(contact)}
                        >
                          🗑 Eliminar
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}

      <ConfirmModal
        isOpen={Boolean(contactToDelete)}
        message={`¿Eliminar a ${contactToDelete?.contactName ?? "este contacto"}?`}
        onCancel={() => setContactToDelete(null)}
        onConfirm={confirmDelete}
      />
    </section>
  );
}
