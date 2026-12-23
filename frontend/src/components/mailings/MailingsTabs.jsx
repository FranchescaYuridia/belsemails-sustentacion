import { NavLink } from "react-router";
import "../../styles/Clients.css";

function MailingsTabs() {
  return (
    <nav className="clients-tabs" aria-label="Secciones de envíos">
      <NavLink to="/mailings" end>
        Historial
      </NavLink>
      <NavLink to="/mailings/new">Destinatarios</NavLink>
    </nav>
  );
}

export default MailingsTabs;
