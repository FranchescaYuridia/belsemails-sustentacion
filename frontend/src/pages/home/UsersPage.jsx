import { useContext, useEffect, useState } from "react";

import ConfirmModal from "../../components/common/ConfirmModal";
import Notice from "../../components/common/Notice";
import { AuthContext } from "../../context/AuthContext";
import { useAsyncData } from "../../hooks/useAsyncData";
import {
  createUser,
  deleteUser,
  getPermissions,
  getRoles,
  getUsers,
  updateRolePermissions,
  updateUser
} from "../../services/userService";
import "../../styles/Clients.css";

const ROLE_LABELS = {
  SISTEMAS: "Sistemas",
  MARKETING: "Marketing",
  ASESOR_COMERCIAL: "Asesor comercial",
  ASESOR: "Asesor comercial"
};

const PERMISSION_LABELS = {
  TEMPLATE_READ: "Consultar plantillas",
  TEMPLATE_CREATE: "Crear plantillas",
  TEMPLATE_UPDATE: "Editar plantillas",
  TEMPLATE_DELETE: "Eliminar plantillas",
  CAMPAIGN_READ: "Consultar campañas",
  CAMPAIGN_CREATE: "Crear campañas",
  CAMPAIGN_UPDATE: "Editar campañas",
  CAMPAIGN_DELETE: "Eliminar campañas",
  CLIENT_READ: "Consultar clientes",
  CLIENT_CREATE: "Crear clientes",
  CLIENT_UPDATE: "Editar clientes",
  CLIENT_DELETE: "Eliminar clientes",
  CLIENT_PORTFOLIO_READ: "Ver la cartera propia",
  CLIENT_OPT_OUT: "Gestionar bajas de correo",
  MAILING_READ: "Consultar envíos",
  MAILING_SEND: "Enviar campañas"
};

const loadAccess = () => Promise.all([getUsers(), getRoles(), getPermissions()]);

function roleLabel(roleName) {
  return ROLE_LABELS[roleName] ?? roleName;
}

function permissionLabel(permission) {
  const label = PERMISSION_LABELS[permission] ?? permission;
  return label.charAt(0).toLowerCase() + label.slice(1);
}

function UserForm({ initialData, roles, onSubmit, onCancel }) {
  const [userName, setUserName] = useState(initialData?.userName ?? "");
  const [email, setEmail] = useState(initialData?.email ?? "");
  const [password, setPassword] = useState("");
  const [roleName, setRoleName] = useState(initialData?.roleName ?? roles[0]?.roleName ?? "");
  const [active, setActive] = useState(initialData?.active ?? true);
  const [message, setMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);
  const editing = Boolean(initialData?.userId);

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage("");
    if (!userName.trim() || !email.trim() || !roleName) {
      setMessage("Completa el nombre, el correo y el rol.");
      return;
    }
    if (!editing && password.length < 8) {
      setMessage("La contraseña debe tener al menos 8 caracteres.");
      return;
    }
    if (editing && password && password.length < 8) {
      setMessage("La contraseña nueva debe tener al menos 8 caracteres.");
      return;
    }

    setIsSubmitting(true);
    try {
      const body = {
        userName: userName.trim(),
        email: email.trim(),
        roleName,
        active
      };
      if (password) {
        body.password = password;
      }
      await onSubmit(body);
    } catch (submitError) {
      setMessage(submitError.message);
      setIsSubmitting(false);
    }
  }

  return (
    <form className="clients-form" onSubmit={handleSubmit}>
      <h2>{editing ? "Editar cuenta" : "Nueva cuenta"}</h2>
      <div className="clients-form-grid">
        <div className="clients-field">
          <label htmlFor="user-name">Nombre</label>
          <input
            id="user-name"
            value={userName}
            onChange={(event) => setUserName(event.target.value)}
          />
        </div>
        <div className="clients-field">
          <label htmlFor="user-email">Correo</label>
          <input
            id="user-email"
            type="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
          />
        </div>
        <div className="clients-field">
          <label htmlFor="user-password">Contraseña</label>
          <input
            id="user-password"
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            placeholder={editing ? "En blanco para no cambiarla" : ""}
          />
        </div>
        <div className="clients-field">
          <label htmlFor="user-role">Rol</label>
          <select
            id="user-role"
            value={roleName}
            onChange={(event) => setRoleName(event.target.value)}
          >
            {roles.map((role) => (
              <option key={role.roleName} value={role.roleName}>
                {roleLabel(role.roleName)}
              </option>
            ))}
          </select>
        </div>
        <div className="clients-field clients-checkbox-field">
          <label htmlFor="user-active">
            <input
              id="user-active"
              type="checkbox"
              checked={active}
              onChange={(event) => setActive(event.target.checked)}
            />
            Cuenta activa
          </label>
        </div>
      </div>
      {message && <p className="validation-message">{message}</p>}
      <div className="clients-form-actions">
        <button className="clients-button" type="submit" disabled={isSubmitting}>
          {isSubmitting ? "Guardando…" : "Guardar"}
        </button>
        <button className="clients-button clients-button-secondary" type="button" onClick={onCancel}>
          Cancelar
        </button>
      </div>
    </form>
  );
}

export default function UsersPage() {
  const { email } = useContext(AuthContext);
  const { data, error, loading, reload } = useAsyncData(loadAccess);
  const [users, roles, permissions] = data ?? [[], [], []];
  const [drafts, setDrafts] = useState({});
  const [editing, setEditing] = useState(null);
  const [userToDelete, setUserToDelete] = useState(null);
  const [notice, setNotice] = useState(null);
  const [savingRole, setSavingRole] = useState("");

  useEffect(() => {
    if (!roles.length) {
      return;
    }
    setDrafts(Object.fromEntries(roles.map((role) => [role.roleName, [...role.permissions]])));
  }, [roles]);

  function isSelf(user) {
    return email && user.email.toLowerCase() === email.toLowerCase();
  }

  async function handleSave(body) {
    if (editing === "new") {
      await createUser(body);
      setNotice({ type: "success", text: "Cuenta creada. Ya puede entrar con ese correo." });
    } else {
      await updateUser(editing.userId, body);
      setNotice({ type: "success", text: "Cuenta actualizada." });
    }
    setEditing(null);
    reload();
  }

  async function toggleActive(user) {
    try {
      await updateUser(user.userId, {
        userName: user.userName,
        email: user.email,
        roleName: user.roleName,
        active: !user.active
      });
      setNotice({
        type: "success",
        text: user.active
          ? "Cuenta desactivada. Esa persona ya no puede entrar."
          : "Cuenta activada."
      });
      reload();
    } catch (toggleError) {
      setNotice({ type: "error", text: toggleError.message });
    }
  }

  async function confirmDelete() {
    try {
      await deleteUser(userToDelete.userId);
      setNotice({ type: "success", text: "Cuenta eliminada." });
      reload();
    } catch (deleteError) {
      setNotice({ type: "error", text: deleteError.message });
    } finally {
      setUserToDelete(null);
    }
  }

  async function setPermission(roleName, permission, enabled) {
    const current = drafts[roleName]
      ?? roles.find((role) => role.roleName === roleName)?.permissions
      ?? [];
    const next = enabled
      ? [...new Set([...current, permission])]
      : current.filter((item) => item !== permission);

    setDrafts((existing) => ({ ...existing, [roleName]: next }));
    setSavingRole(roleName);
    try {
      await updateRolePermissions(roleName, next);
      setNotice({
        type: "success",
        text: enabled
          ? `${roleLabel(roleName)} ahora puede ${permissionLabel(permission)}.`
          : `${roleLabel(roleName)} ya no puede ${permissionLabel(permission)}.`
      });
      reload();
    } catch (saveError) {
      setNotice({ type: "error", text: saveError.message });
      reload();
    } finally {
      setSavingRole("");
    }
  }

  return (
    <section className="clients-page">
      <h1 className="templates-title">Usuarios y permisos</h1>
      <p className="clients-help">
        El rol decide qué puede hacer cada cuenta. Al marcar o desmarcar un permiso, el cambio queda guardado para todas las cuentas de ese rol.
      </p>
      <Notice notice={notice} />
      {error && <Notice notice={{ type: "error", text: error }} />}
      {loading && <p className="clients-muted">Cargando usuarios…</p>}

      {editing ? (
        <UserForm
          key={editing === "new" ? "new" : editing.userId}
          initialData={editing === "new" ? null : editing}
          roles={roles}
          onSubmit={handleSave}
          onCancel={() => setEditing(null)}
        />
      ) : (
        data && (
          <>
            <div className="clients-toolbar">
              <button className="clients-button" type="button" onClick={() => setEditing("new")}>
                Nuevo usuario
              </button>
            </div>
            <div className="clients-table-wrapper">
              <table className="clients-table">
                <thead>
                  <tr>
                    <th>Usuario</th>
                    <th>Rol</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((user) => (
                    <tr key={user.userId}>
                      <td>
                        <strong>{user.userName}</strong>
                        <br />
                        <span className="clients-muted">{user.email}</span>
                      </td>
                      <td>{roleLabel(user.roleName)}</td>
                      <td>{user.active ? "Activa" : "Inactiva"}</td>
                      <td className="clients-actions">
                        <button className="edit-button" type="button" onClick={() => setEditing(user)}>
                          Editar
                        </button>
                        {!isSelf(user) && (
                          <button className="clients-button-small" type="button" onClick={() => toggleActive(user)}>
                            {user.active ? "Desactivar" : "Activar"}
                          </button>
                        )}
                        {!isSelf(user) && (
                          <button className="delete-button" type="button" onClick={() => setUserToDelete(user)}>
                            Eliminar
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <h2>Permisos de cada rol</h2>
            <div className="role-board">
              {roles.map((role) => (
                <section key={role.roleName} className="role-card">
                  <h3>{roleLabel(role.roleName)}</h3>
                  <div className="permission-grid">
                    {permissions.map((permission) => {
                      const selected = (drafts[role.roleName] ?? role.permissions).includes(permission);
                      return (
                        <label key={permission} htmlFor={`${role.roleName}-${permission}`}>
                          <input
                            id={`${role.roleName}-${permission}`}
                            type="checkbox"
                            checked={selected}
                            disabled={savingRole === role.roleName}
                            onClick={(event) => {
                              event.preventDefault();
                              if (savingRole) {
                                return;
                              }
                              setPermission(role.roleName, permission, !selected);
                            }}
                            onChange={() => {}}
                          />
                          {PERMISSION_LABELS[permission] ?? permission}
                        </label>
                      );
                    })}
                  </div>
                </section>
              ))}
            </div>
          </>
        )
      )}

      <ConfirmModal
        isOpen={Boolean(userToDelete)}
        message={
          userToDelete
            ? `¿Eliminar la cuenta de ${userToDelete.userName}? Si tiene contactos, el sistema pedirá desactivarla.`
            : ""
        }
        onCancel={() => setUserToDelete(null)}
        onConfirm={confirmDelete}
      />
    </section>
  );
}
