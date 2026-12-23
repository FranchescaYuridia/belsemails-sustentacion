import { Link } from "react-router";
import TemplateList from "../../components/templates/TemplateList";
import Sidebar from "../../components/layout/Sidebar";
import "../../styles/TemplatesPage.css";
import AllowIf from "../../components/auth/AllowIf";


function TemplatesPage() {
  return (
    <div className="templates-page">
      <Sidebar />

      <main className="templates-content">
        <div className="templates-header">
          <h1 className="templates-title">
            Administración de plantillas
          </h1>
        </div>

        <TemplateList />

        <AllowIf permission="TEMPLATE_CREATE">
          <div className="create-template-container">
            <Link
              className="create-template-button"
              to="/templates/create"
            >
              + Crear nueva plantilla
            </Link>
          </div>
        </AllowIf>
      </main>
    </div>
  );
}
export default TemplatesPage;