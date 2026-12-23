import { Outlet } from "react-router";
import Sidebar from "./Sidebar";
import "../../styles/TemplatesPage.css";

// Marco comun de las pantallas: barra lateral a la izquierda y el contenido de la ruta a la derecha.
function AppLayout() {
  return (
    <div className="templates-page">
      <Sidebar />

      <main className="templates-content">
        <Outlet />
      </main>
    </div>
  );
}

export default AppLayout;
