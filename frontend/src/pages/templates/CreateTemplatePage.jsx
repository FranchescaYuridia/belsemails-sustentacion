import { Link } from "react-router";
import TemplateForm from "../../components/templates/TemplateForm";

function CreateTemplatePage() {
  return (
    <main>
      <Link to="/templates">
        Volver a plantillas
      </Link>

      <h1>Crear plantilla</h1>

      <TemplateForm />
    </main>
  );
}

export default CreateTemplatePage;