//Este archivo se comunica con spring
const API_URL = "http://localhost:8080/api/v1/templates";

export async function getTemplates() {
  const response = await fetch(API_URL);

  if (!response.ok) {
    throw new Error("No se pudieron obtener las plantillas");
  }

  return response.json();
}

export async function createTemplate(templateRequest) {
  const response = await fetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    //Envia los datos como JSON al endpoint
    body: JSON.stringify(templateRequest)
  });

  if (!response.ok) {
    throw new Error("No se pudo crear la plantilla");
  }

  return response.json();
}

export async function updateTemplate(templateId, templateRequest) {
  const response = await fetch(`${API_URL}/${templateId}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(templateRequest)
  });

  if (!response.ok) {
    throw new Error("No se pudo actualizar la plantilla");
  }

  return response.json();
}

export async function deleteTemplate(templateId) {
  const response = await fetch(`${API_URL}/${templateId}`, {
    method: "DELETE"
  });

  if (!response.ok) {
    throw new Error("No se pudo eliminar la plantilla");
  }
}

export async function getTemplateById(templateId) {
  const response = await fetch(`${API_URL}/${templateId}`);

  if (!response.ok) {
    throw new Error("No se pudo obtener la plantilla");
  }

  return response.json();
}