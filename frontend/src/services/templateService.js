import { apiFetch } from "./apiClient";
import { getErrorMessage } from "./httpHelpers";
import { API_BASE_URL } from "../config";

//Este archivo se comunica con spring
const API_URL = `${API_BASE_URL}/templates`;

export async function getTemplates() {
  const response = await apiFetch(API_URL);

  if (!response.ok) {
    throw new Error("No se pudieron obtener las plantillas");
  }

  return response.json();
}

export async function createTemplate(templateRequest) {
  const response = await apiFetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    //Envia los datos como JSON al endpoint
    body: JSON.stringify(templateRequest)
  });

  if (!response.ok) {
    const message = await getErrorMessage(
      response,
      "No se pudo crear la plantilla"
    );

    throw new Error(message);
  }

  return response.json();
}

export async function updateTemplate(templateId, templateRequest) {
  const response = await apiFetch(`${API_URL}/${templateId}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(templateRequest)
  });

  if (!response.ok) {
    const message = await getErrorMessage(
      response,
      "No se pudo actualizar la plantilla"
    );

    throw new Error(message);
  }

  return response.json();
}

export async function deleteTemplate(templateId) {
  const response = await apiFetch(`${API_URL}/${templateId}`, {
    method: "DELETE"
  });

  if (!response.ok) {
    // El backend explica el motivo (por ejemplo, "la plantilla esta en uso por campañas").
    throw new Error(
      await getErrorMessage(response, "No se pudo eliminar la plantilla")
    );
  }
}

export async function getTemplateById(templateId) {
  const response = await apiFetch(`${API_URL}/${templateId}`);

  if (!response.ok) {
    throw new Error("No se pudo obtener la plantilla");
  }

  return response.json();
}