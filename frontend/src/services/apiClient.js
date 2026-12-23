import { API_BASE_URL } from "../config";

const AUTH_URL = `${API_BASE_URL}/auth`;

let accessToken = sessionStorage.getItem("accessToken");
let refreshPromise = null;
let isSigningOut = false;

export function setApiToken(token) {
  accessToken = token;

  if (token) {
    sessionStorage.setItem("accessToken", token);
  } else {
    sessionStorage.removeItem("accessToken");
  }

  window.dispatchEvent(
    new CustomEvent("auth-token-changed", {
      detail: token
    })
  );
}

async function requestNewToken() {
  const response = await fetch(`${AUTH_URL}/refresh`, {
    method: "POST",
    credentials: "include",
    headers: {
      "X-Refresh-Request": "true"
    }
  });

  if (!response.ok) {
    if (response.status === 401) {
      setApiToken(null);
    }

    throw new Error(
      response.status === 401
        ? "Tu sesión venció. Inicia sesión nuevamente."
        : "No se pudo renovar la sesión. Inténtalo nuevamente."
    );
  }

  const data = await response.json();

  if (!data.accessToken) {
    throw new Error("El servidor no devolvió el token de acceso.");
  }

  setApiToken(data.accessToken);
  return data.accessToken;
}

function refreshAccessToken() {
  // Las peticiones simultáneas esperan la misma renovación.
  if (!refreshPromise) {
    refreshPromise = requestNewToken().finally(() => {
      refreshPromise = null;
    });
  }

  return refreshPromise;
}

export async function apiFetch(url, options = {}) {
  if (isSigningOut) {
    throw new Error("Se está cerrando la sesión.");
  }

  const tokenUsed = accessToken;

  function sendRequest(token) {
    const headers = new Headers(options.headers);

    if (token) {
      headers.set("Authorization", `Bearer ${token}`);
    } else {
      headers.delete("Authorization");
    }

    return fetch(url, {
      ...options,
      headers
    });
  }

  const response = await sendRequest(tokenUsed);

  if (response.status !== 401 || !tokenUsed || isSigningOut) {
    return response;
  }

  // Otra petición podría haber renovado el token mientras esperábamos.
  if (accessToken === tokenUsed) {
    await refreshAccessToken();
  }

  if (!accessToken || isSigningOut) {
    return response;
  }

  // Repetimos una sola vez, usando el token nuevo.
  return sendRequest(accessToken);
}

export async function logoutSession() {
  isSigningOut = true;

  try {
    // Si había una renovación, esperamos para cerrar con la cookie actual.
    if (refreshPromise) {
      await refreshPromise.catch(() => {});
    }

    const response = await fetch(`${AUTH_URL}/logout`, {
      method: "POST",
      credentials: "include",
      headers: {
        "X-Refresh-Request": "true"
      }
    });

    if (!response.ok) {
      throw new Error("No se pudo cerrar la sesión. Inténtalo nuevamente.");
    }

    setApiToken(null);
  } finally {
    isSigningOut = false;
  }
}