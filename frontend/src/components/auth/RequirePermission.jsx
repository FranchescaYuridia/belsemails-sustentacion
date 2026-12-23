//Muestra las pantallas segun los permisos

import { useContext } from "react";
import { Link } from "react-router";
import { AuthContext } from "../../context/AuthContext";
import "../../styles/AuthPages.css";

function RequirePermission({ permission, children }) {
  const { hasPermission } = useContext(AuthContext);

  if (!hasPermission(permission)) {
    return (
        <main className="auth-page">
          <section
            className="auth-card auth-card-restricted"
            aria-labelledby="restricted-title"
          >
            <span className="auth-brand">BELSEMERCH</span>

            <div className="auth-restricted-icon" aria-hidden="true">
              !
            </div>

            <h1 id="restricted-title" className="auth-title">
              Acceso restringido
            </h1>

            <p className="auth-description">
              Tu cuenta no tiene permiso para acceder a esta pantalla.
              Puedes volver y continuar con las opciones disponibles.
            </p>

            <Link className="auth-primary" to="/">
              Volver al inicio
            </Link>
          </section>
        </main>
      );
  }

  return children;
}

export default RequirePermission;