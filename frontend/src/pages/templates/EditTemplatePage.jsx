import { useEffect, useState } from "react";
import "../../styles/TemplateEditorPage.css";
import {
  Link,
  useNavigate,
  useParams
} from "react-router";

import TemplateForm from "../../components/templates/TemplateForm";

import {
  getTemplateById,
  updateTemplate
} from "../../services/templateService";

function EditTemplatePage() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [template, setTemplate] = useState(null);
  const [message, setMessage] = useState(
    "Cargando plantilla..."
  );

  useEffect(() => {
    async function loadTemplate() {
      try {
        const data = await getTemplateById(id);
        setTemplate(data);
        setMessage("");
      } catch (error) {
        setMessage(error.message);
      }
    }

    loadTemplate();
  }, [id]);

  async function handleUpdate(templateRequest) {
    await updateTemplate(id, templateRequest);
    navigate("/templates");
  }

  if (!template) {
    return (
      <main className="template-form-page">
        <Link to="/templates">
          Volver a plantillas
        </Link>

        <p>{message}</p>
      </main>
    );
  }

  return (
    <main className="template-form-page">
      <h1>Editar plantilla</h1>

      <TemplateForm
        initialData={template}
        onSubmit={handleUpdate}
        submitLabel="Guardar cambios"
      />
    </main>
  );
}

export default EditTemplatePage;