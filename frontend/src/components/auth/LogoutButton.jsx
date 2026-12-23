import { useContext } from "react";
import { useNavigate } from "react-router";
import { AuthContext } from "../../context/AuthContext";

function LogoutButton() {
  const { signOut } = useContext(AuthContext);
  const navigate = useNavigate();

async function handleLogout() {
  try {
    await signOut();
    navigate("/login", { replace: true });
  } catch (error) {
    window.alert(error.message);
  }
}

  return (
    <button
    className="logout-button"
    type="button"
    onClick={handleLogout}
    >
    Cerrar sesión
    </button>
  );
}

export default LogoutButton;