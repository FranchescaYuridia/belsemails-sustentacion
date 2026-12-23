import { API_BASE_URL } from "../config";
import { requestJson } from "./httpHelpers";

const API_URL = `${API_BASE_URL}/auth`;

export async function login({ email, password }) {
  const response = await fetch(`${API_URL}/login`, {
    method: "POST",
    credentials: "include",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ email, password })
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    const defaultMessage =
      response.status === 401
        ? "Correo o contraseña incorrectos."
        : "No se pudo iniciar sesión.";

    throw new Error(data?.message || defaultMessage);
  }

  if (!data?.accessToken) {
    throw new Error("El servidor no devolvió el token de acceso.");
  }

  return data;
}

export function getCurrentUser() {
  return requestJson(`${API_URL}/me`, {}, "No se pudo cargar la cuenta");
}