import { apiFetch } from "./apiClient";
import { API_BASE_URL } from "../config";

const API_URL = `${API_BASE_URL}/variables`;

export async function getVariables() {
  const response = await apiFetch(API_URL);

  if (!response.ok) {
    throw new Error("No se pudieron cargar las variables");
  }

  return response.json();
}