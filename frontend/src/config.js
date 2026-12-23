// Direccion base del backend. Se cambia con la variable VITE_API_BASE_URL (ver .env.example).
export const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api/v1"
).replace(/\/$/, "");
