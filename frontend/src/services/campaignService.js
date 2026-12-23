import { apiFetch } from "./apiClient";
import { getErrorMessage } from "./httpHelpers";
import { API_BASE_URL } from "../config";

const API_URL = `${API_BASE_URL}/campaigns`;


export async function getCampaigns() {
  const response = await apiFetch(API_URL);

  if (!response.ok) {
    throw new Error("No se pudieron cargar las campañas");
  }

  return response.json();
}

export async function getCampaignById(campaignId) {
  const response = await apiFetch(
    `${API_URL}/${campaignId}`
  );

  if (!response.ok) {
    throw new Error("No se pudo cargar la campaña");
  }

  return response.json();
}

export async function createCampaign(campaignRequest) {
  const response = await apiFetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    //Envia los datos como JSON al endpoint
    body: JSON.stringify(campaignRequest)
  });

  if (!response.ok) {
    const message = await getErrorMessage(
      response,
      "No se pudo crear la campaña"
    );

    throw new Error(message);
  }

  return response.json();
}

export async function updateCampaign(campaignId,campaignRequest ) {
    const response = await apiFetch(`${API_URL}/${campaignId}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(campaignRequest)
  });

  if (!response.ok) {
    const message = await getErrorMessage(
      response,
      "No se pudo actualizar la campaña"
    );

    throw new Error(message);
    }

    return response.json();
}

export async function deleteCampaign(campaignId) {
  const response = await apiFetch(`${API_URL}/${campaignId}`, {
    method: "DELETE"
  });

  if (!response.ok) {
    throw new Error("No se pudo eliminar la campaña");
  }
}