import { useContext, useState } from "react";

import AllowIf from "../../components/auth/AllowIf";
import { AuthContext } from "../../context/AuthContext";
import ClientsTabs from "../../components/clients/ClientsTabs";
import ContactForm from "../../components/clients/ContactForm";
import TagChips from "../../components/clients/TagChips";
import ConfirmModal from "../../components/common/ConfirmModal";
import Notice from "../../components/common/Notice";
import SearchBar from "../../components/common/SearchBar";
import { useAsyncData } from "../../hooks/useAsyncData";
import {
  createContact,
  deleteContact,
  getCompanies,
  getContacts,
  getSalesAdvisors,
  getTags,
  setEmailConsent,
  updateContact
} from "../../services/clientService";
import {
  CLIENT_KIND_LABELS,
  companyLabel,
  segmentTags
} from "../../utils/clientLabels";
import "../../styles/Clients.css";

const loadPageData = () =>
  Promise.all([
    getContacts(),
    getCompanies(),
    getSalesAdvisors(),
    getTags()
  ]);

function ContactsPage() {
  const { hasPermission } = useContext(AuthContext);
  const { data, error, loading, reload } = useAsyncData(loadPageData);
  const [contacts, companies, advisors, tags] = data ?? [[], [], [], []];

  const [search, setSearch] = useState("");
  const [companyFilter, setCompanyFilter] = useState("");
  const [kindFilter, setKindFilter] = useState("");
  const [tagFilter, setTagFilter] = useState("");
  const [acceptsFilter, setAcceptsFilter] = useState("");
  const [editing, setEditing] = useState(null);
  const [contactToDelete, setContactToDelete] = useState(null);
  const [notice, setNotice] = useState(null);

  const searchText = search.trim().toLowerCase();
  const filteredContacts = contacts.filter((contact) => {
    const matchesSearch =
      contact.contactName.toLowerCase().includes(searchText) ||
      contact.contactEmail.toLowerCase().includes(searchText) ||
      companyLabel(contact.companyName).toLowerCase().includes(searchText);

    const matchesCompany =
      !companyFilter || contact.companyId === Number(companyFilter);

    const matchesKind = !kindFilter || contact.clientKind === kindFilter;

    const matchesTag =
      !tagFilter ||
      segmentTags(contact).some((tag) => tag.tagId === Number(tagFilter));

    const matchesAccepts =
      !acceptsFilter ||
      String(contact.acceptsEmails) === acceptsFilter;

    return matchesSearch && matchesCompany && matchesKind && matchesTag && matchesAccepts;
  });

  async function handleSave(contactRequest) {
    if (editing === "new") {
      await createContact(contactRequest);
      setNotice({ type: "success", text: "Contacto creado correctamente." });
    } else {
      await updateContact(editing.contactId, contactRequest);
      setNotice({
        type: "success",
        text: "Contacto actualizado correctamente."
      });
    }

    setEditing(null);
    reload();
  }

  async function changeConsent(contact) {
    try {
      await setEmailConsent(contact.contactId, !contact.acceptsEmails);
      setNotice({
        type: "success",
        text: contact.acceptsEmails
          ? "El contacto quedó dado de baja."
          : "El contacto vuelve a aceptar correos."
      });
      reload();
    } catch (consentError) {
      setNotice({ type: "error", text: consentError.message });
    }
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
      <h1 className="templates-title">Clientes</h1>
      <ClientsTabs />

      <Notice notice={notice} />
      {error && <Notice notice={{ type: "error", text: error }} />}

      {editing ? (
        <ContactForm
          key={editing === "new" ? "new" : editing.contactId}
          initialData={editing === "new" ? null : editing}
          companies={companies}
          advisors={advisors}
          tags={tags}
          onSubmit={handleSave}
          onCancel={() => setEditing(null)}
        />
      ) : (
        <>
          <div className="clients-toolbar">
            <SearchBar
              value={search}
              onChange={setSearch}
              placeholder="Buscar por nombre, correo o empresa..."
            />

            <select
              className="clients-select"
              aria-label="Filtrar por empresa"
              value={companyFilter}
              onChange={(event) => setCompanyFilter(event.target.value)}
            >
              <option value="">Todas las empresas</option>
              {companies.map((company) => (
                <option key={company.companyId} value={company.companyId}>
                  {company.companyName}
                </option>
              ))}
            </select>

            <select
              className="clients-select"
              aria-label="Filtrar por tipo de cliente"
              value={kindFilter}
              onChange={(event) => setKindFilter(event.target.value)}
            >
              <option value="">Empresas y contactos individuales</option>
              {Object.entries(CLIENT_KIND_LABELS).map(([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              ))}
            </select>

            <select
              className="clients-select"
              aria-label="Filtrar por etiqueta"
              value={tagFilter}
              onChange={(event) => setTagFilter(event.target.value)}
            >
              <option value="">Todas las etiquetas</option>
              {tags.map((tag) => (
                <option key={tag.tagId} value={tag.tagId}>
                  {tag.tagName}
                </option>
              ))}
            </select>

            <select
              className="clients-select"
              aria-label="Filtrar por consentimiento"
              value={acceptsFilter}
              onChange={(event) => setAcceptsFilter(event.target.value)}
            >
              <option value="">Aceptan y no aceptan correos</option>
              <option value="true">Aceptan correos</option>
              <option value="false">No aceptan correos</option>
            </select>

            <AllowIf permission="CLIENT_CREATE">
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
            </AllowIf>
          </div>

          {loading && <p className="clients-muted">Cargando contactos...</p>}

          {!loading && !error && contacts.length === 0 && (
            <p className="clients-muted">
              Todavía no hay contactos registrados.
            </p>
          )}

          {filteredContacts.length > 0 && (
            <div className="clients-table-wrapper">
              <table className="clients-table">
                <thead>
                  <tr>
                    <th>Contacto</th>
                    <th>Tipo de cliente</th>
                    <th>Empresa</th>
                    <th>Segmentación</th>
                    <th>Asesor</th>
                    <th>Correos</th>
                    <th aria-label="Acciones" />
                  </tr>
                </thead>
                <tbody>
                  {filteredContacts.map((contact) => (
                    <tr key={contact.contactId}>
                      <td>
                        <strong>{contact.contactName}</strong>
                        <br />
                        <span className="clients-muted">
                          {contact.contactEmail}
                        </span>
                      </td>
                      <td>{CLIENT_KIND_LABELS[contact.clientKind]}</td>
                      <td>{companyLabel(contact.companyName)}</td>
                      <td>
                        <TagChips tags={segmentTags(contact)} />
                      </td>
                      <td>{contact.salesAdvisorName}</td>
                      <td>
                        <span
                          className={`status-pill ${
                            contact.acceptsEmails
                              ? "status-pill-ok"
                              : "status-pill-off"
                          }`}
                        >
                          {contact.acceptsEmails ? "Acepta" : "No acepta"}
                        </span>
                      </td>
                      <td className="clients-actions">
                        {hasPermission("CLIENT_OPT_OUT") && !hasPermission("CLIENT_UPDATE") && (
                          <button
                            className="edit-button"
                            type="button"
                            onClick={() => changeConsent(contact)}
                          >
                            {contact.acceptsEmails ? "Dar de baja" : "Reactivar"}
                          </button>
                        )}
                        <AllowIf permission="CLIENT_UPDATE">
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
                        </AllowIf>
                        <AllowIf permission="CLIENT_DELETE">
                          <button
                            className="delete-button"
                            type="button"
                            onClick={() => setContactToDelete(contact)}
                          >
                            🗑 Eliminar
                          </button>
                        </AllowIf>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {contacts.length > 0 && filteredContacts.length === 0 && (
            <p className="clients-muted">
              No se encontraron contactos con esos filtros.
            </p>
          )}
        </>
      )}

      <ConfirmModal
        isOpen={Boolean(contactToDelete)}
        message={`¿Estás segura de que deseas eliminar a “${contactToDelete?.contactName}”?`}
        onCancel={() => setContactToDelete(null)}
        onConfirm={confirmDelete}
      />
    </section>
  );
}

export default ContactsPage;
