import { apiFetch } from "./apiClient";

// Lee el mensaje de error que envia el backend; si no hay, usa uno por defecto.
export async function getErrorMessage(response, fallbackMessage) {
  try {
    const errorData = await response.json();
    return errorData.message || fallbackMessage;
  } catch {
    return fallbackMessage;
  }
}

// Hace una peticion autenticada y devuelve el JSON. Si falla, lanza un Error con un mensaje legible.
export async function requestJson(url, options, fallbackMessage) {
  const hasBody = options?.body !== undefined;

  const response = await apiFetch(url, {
    ...options,
    headers: {
      ...(hasBody ? { "Content-Type": "application/json" } : {}),
      ...options?.headers
    },
    body: hasBody ? JSON.stringify(options.body) : undefined
  });

  if (!response.ok) {
    throw new Error(await getErrorMessage(response, fallbackMessage));
  }

  // 204 No Content (por ejemplo, al borrar) no trae cuerpo.
  return response.status === 204 ? null : response.json();
}
