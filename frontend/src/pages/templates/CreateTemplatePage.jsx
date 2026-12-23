import { useNavigate } from "react-router";
import TemplateForm from "../../components/templates/TemplateForm";
import { createTemplate } from "../../services/templateService";
import "../../styles/TemplateEditorPage.css";

function CreateTemplatePage() {
  const navigate = useNavigate();

  async function handleCreate(templateRequest) {
    await createTemplate(templateRequest);
    navigate("/templates");
  }

  return (
    <main className="template-form-page">
      <h1>Crear plantilla</h1>

      <TemplateForm
        onSubmit={handleCreate}
        submitLabel="Crear plantilla"
      />
    </main>
  );
}

export default CreateTemplatePage;