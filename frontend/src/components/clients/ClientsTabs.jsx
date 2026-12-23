import { NavLink } from "react-router";
import "../../styles/Clients.css";

function ClientsTabs() {
  return (
    <nav className="clients-tabs" aria-label="Secciones de clientes">
      <NavLink to="/clients" end>
        Empresas
      </NavLink>
      <NavLink to="/clients/contacts">Contactos</NavLink>
      <NavLink to="/clients/tags">Etiquetas</NavLink>
    </nav>
  );
}

export default ClientsTabs;
