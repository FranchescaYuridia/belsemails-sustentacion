import { useState } from "react";
import { createTemplate } from "../../services/templateService";

//Esto contiene el formulario y guarda temporalmente lo que le paso
function TemplateForm() {
  const [templateName, setTemplateName] = useState("");
  const [description, setDescription] = useState("");
  const [htmlStructure, setHtmlStructure] = useState("");
  const [status, setStatus] = useState("DRAFT");
  const [message, setMessage] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();

    const templateRequest = {
      templateName,
      description,
      htmlStructure,
      status
    };

    try {
      await createTemplate(templateRequest);
      setMessage("Plantilla creada correctamente");

      setTemplateName("");
      setDescription("");
      setHtmlStructure("");
      setStatus("DRAFT");
    } catch (error) {
      setMessage(error.message);
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <div>
        <label htmlFor="templateName">Nombre</label>

        <input
          id="templateName"
          type="text"
          value={templateName}
          onChange={(event) => setTemplateName(event.target.value)}
        />
      </div>

      <div>
        <label htmlFor="description">Descripción</label>

        <textarea
          id="description"
          value={description}
          onChange={(event) => setDescription(event.target.value)}
        />
      </div>

      <div>
        <label htmlFor="htmlStructure">Estructura HTML</label>

        <textarea
          id="htmlStructure"
          value={htmlStructure}
          onChange={(event) => setHtmlStructure(event.target.value)}
        />
      </div>

      <div>
        <label htmlFor="status">Estado</label>

        <select
          id="status"
          value={status}
          onChange={(event) => setStatus(event.target.value)}
        >
          <option value="DRAFT">Borrador</option>
          <option value="READY">Lista</option>
        </select>
      </div>

      <button type="submit">Crear plantilla</button>
      
      {message && <p>{message}</p>}
    </form>
  );
}

export default TemplateForm;