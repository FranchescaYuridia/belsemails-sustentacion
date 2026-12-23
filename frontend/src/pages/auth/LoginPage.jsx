import { useContext, useState } from "react";
import { Navigate, useNavigate } from "react-router";
import { AuthContext } from "../../context/AuthContext";
import "../../styles/AuthPages.css";

function LoginPage() {
  const { signIn, isAuthenticated } = useContext(AuthContext);
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [message, setMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage("");
    setIsSubmitting(true);

    try {
      await signIn({ email, password });
      navigate("/", { replace: true });
    } catch (error) {
      setMessage(error.message);
    } finally {
      setIsSubmitting(false);
    }
  }

  // Si ya hay sesion iniciada, no tiene sentido mostrar el login otra vez.
  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  return (
    <main className="auth-page">
      <section className="auth-card" aria-labelledby="login-title">
        <header className="auth-header">
          <span className="auth-brand">BELSEMERCH</span>
          <h1 id="login-title" className="auth-title">
            Bienvenida de nuevo
          </h1>
          <p className="auth-description">
            Ingresa a tu cuenta para continuar.
          </p>
        </header>

        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="auth-field">
            <label htmlFor="login-email">Correo electrónico</label>

            <input
              className="auth-input"
              id="login-email"
              type="email"
              autoComplete="username"
              placeholder="nombre@empresa.com"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />
          </div>

          <div className="auth-field">
            <label htmlFor="login-password">Contraseña</label>

            <input
              className="auth-input"
              id="login-password"
              type="password"
              autoComplete="current-password"
              placeholder="Ingresa tu contraseña"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              required
            />
          </div>

          {message && (
            <p role="alert" className="auth-error">
              {message}
            </p>
          )}

          <button
            className="auth-primary"
            type="submit"
            disabled={isSubmitting}
          >
            {isSubmitting ? "Ingresando..." : "Iniciar sesión"}
          </button>
        </form>
      </section>
    </main>
  );
}

export default LoginPage;