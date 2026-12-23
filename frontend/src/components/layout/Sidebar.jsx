import { useContext } from "react";
import { NavLink } from "react-router";
import LogoutButton from "../auth/LogoutButton";
import AllowIf from "../auth/AllowIf";
import { AuthContext } from "../../context/AuthContext";
import { useAsyncData } from "../../hooks/useAsyncData";
import { getCurrentUser } from "../../services/authService";
import "../../styles/Sidebar.css";

// Solo se muestran las secciones que existen y a las que la usuaria tiene permiso.
function Sidebar() {
  const { authorities, hasPermission } = useContext(AuthContext);
  const { data } = useAsyncData(getCurrentUser);

  return (
    <aside className="sidebar">
      <div className="sidebar-user">
        <div className="sidebar-avatar">👤</div>
        <p>{data?.name}</p>
      </div>

      <nav className="sidebar-nav">
        <NavLink to="/" end>Inicio</NavLink>
        {authorities.includes("ROLE_SISTEMAS") && (
          <NavLink to="/users">Usuarios y permisos</NavLink>
        )}
        {hasPermission("CLIENT_PORTFOLIO_READ") && !hasPermission("CLIENT_READ") && (
          <NavLink to="/portfolio">Contactos</NavLink>
        )}
        <AllowIf permission="CLIENT_READ">
          <NavLink to="/clients">Clientes</NavLink>
        </AllowIf>
        <AllowIf permission="CAMPAIGN_READ">
          <NavLink to="/campaigns">Campañas</NavLink>
        </AllowIf>
        <AllowIf permission="MAILING_READ">
          <NavLink to="/mailings">Envíos</NavLink>
        </AllowIf>
        <AllowIf permission="TEMPLATE_READ">
          <NavLink to="/templates">Plantillas</NavLink>
        </AllowIf>
      </nav>

      <div className="sidebar-footer">
        <LogoutButton />
      </div>
    </aside>
  );
}

export default Sidebar;
