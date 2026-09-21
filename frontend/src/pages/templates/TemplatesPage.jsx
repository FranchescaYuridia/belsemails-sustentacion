import { Link } from "react-router";
import TemplateList from "../../components/templates/TemplateList";

function TemplatesPage() {
  return (
    <main>
      <h1>Administración de plantillas</h1>
      
      <Link to="/templates/create">
        Crear nueva plantilla
      </Link>

      <TemplateList />
    </main>
  );
}

export default TemplatesPage;