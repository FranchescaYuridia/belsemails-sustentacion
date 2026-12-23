import { useState } from "react";

import AllowIf from "../../components/auth/AllowIf";
import ClientsTabs from "../../components/clients/ClientsTabs";
import CompanyForm from "../../components/clients/CompanyForm";
import TagChips from "../../components/clients/TagChips";
import ConfirmModal from "../../components/common/ConfirmModal";
import Notice from "../../components/common/Notice";
import SearchBar from "../../components/common/SearchBar";
import { useAsyncData } from "../../hooks/useAsyncData";
import {
  createCompany,
  deleteCompany,
  getCompanies,
  getTags,
  updateCompany
} from "../../services/clientService";
import "../../styles/Clients.css";

// Se define fuera del componente para que sea siempre la misma funcion.
const loadPageData = () => Promise.all([getCompanies(), getTags()]);

function CompaniesPage() {
  const { data, error, loading, reload } = useAsyncData(loadPageData);
  const [companies, tags] = data ?? [[], []];

  const [search, setSearch] = useState("");
  const [tagFilter, setTagFilter] = useState("");
  // null = formulario cerrado, "new" = crear, objeto = editar esa empresa
  const [editing, setEditing] = useState(null);
  const [companyToDelete, setCompanyToDelete] = useState(null);
  const [notice, setNotice] = useState(null);

  const searchText = search.trim().toLowerCase();
  const filteredCompanies = companies.filter((company) => {
    const matchesSearch =
      company.companyName.toLowerCase().includes(searchText) ||
      company.ruc.includes(searchText);

    const matchesTag =
      !tagFilter ||
      company.tags.some((tag) => tag.tagId === Number(tagFilter));

    return matchesSearch && matchesTag;
  });

  async function handleSave(companyRequest) {
    if (editing === "new") {
      await createCompany(companyRequest);
      setNotice({ type: "success", text: "Empresa creada correctamente." });
    } else {
      await updateCompany(editing.companyId, companyRequest);
      setNotice({
        type: "success",
        text: "Empresa actualizada correctamente."
      });
    }

    setEditing(null);
    reload();
  }

  async function confirmDelete() {
    try {
      await deleteCompany(companyToDelete.companyId);
      setNotice({ type: "success", text: "Empresa eliminada." });
      reload();
    } catch (deleteError) {
      setNotice({ type: "error", text: deleteError.message });
    } finally {
      setCompanyToDelete(null);
    }
  }

  return (
    <section className="clients-page">
      <h1 className="templates-title">Clientes</h1>
      <ClientsTabs />

      <Notice notice={notice} />
      {error && <Notice notice={{ type: "error", text: error }} />}

      {editing ? (
        <CompanyForm
          key={editing === "new" ? "new" : editing.companyId}
          initialData={editing === "new" ? null : editing}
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
              placeholder="Buscar por nombre o RUC..."
            />

            <select
              className="clients-select"
              aria-label="Filtrar por sector"
              value={tagFilter}
              onChange={(event) => setTagFilter(event.target.value)}
            >
              <option value="">Todos los sectores</option>
              {tags.map((tag) => (
                <option key={tag.tagId} value={tag.tagId}>
                  {tag.tagName}
                </option>
              ))}
            </select>

            <AllowIf permission={["CLIENT_CREATE", "CLIENT_READ"]}>
              <button
                className="clients-button"
                type="button"
                onClick={() => {
                  setNotice(null);
                  setEditing("new");
                }}
              >
                + Nueva empresa
              </button>
            </AllowIf>
          </div>

          {loading && <p className="clients-muted">Cargando empresas...</p>}

          {!loading && !error && companies.length === 0 && (
            <p className="clients-muted">
              Todavía no hay empresas registradas.
            </p>
          )}

          {filteredCompanies.length > 0 && (
            <div className="clients-table-wrapper">
              <table className="clients-table">
                <thead>
                  <tr>
                    <th>RUC</th>
                    <th>Empresa</th>
                    <th>Sector</th>
                    <th aria-label="Acciones" />
                  </tr>
                </thead>
                <tbody>
                  {filteredCompanies.map((company) => (
                    <tr key={company.companyId}>
                      <td>{company.ruc}</td>
                      <td>{company.companyName}</td>
                      <td>
                        <TagChips tags={company.tags} />
                      </td>
                      <td className="clients-actions">
                        <AllowIf permission={["CLIENT_UPDATE", "CLIENT_READ"]}>
                          <button
                            className="edit-button"
                            type="button"
                            onClick={() => {
                              setNotice(null);
                              setEditing(company);
                            }}
                          >
                            ✎ Editar
                          </button>
                        </AllowIf>
                        <AllowIf permission={["CLIENT_DELETE", "CLIENT_READ"]}>
                          <button
                            className="delete-button"
                            type="button"
                            onClick={() => setCompanyToDelete(company)}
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

          {companies.length > 0 && filteredCompanies.length === 0 && (
            <p className="clients-muted">
              No se encontraron empresas con esos filtros.
            </p>
          )}
        </>
      )}

      <ConfirmModal
        isOpen={Boolean(companyToDelete)}
        message={`¿Estás segura de que deseas eliminar “${companyToDelete?.companyName}”?`}
        onCancel={() => setCompanyToDelete(null)}
        onConfirm={confirmDelete}
      />
    </section>
  );
}

export default CompaniesPage;
