import { API_BASE_URL } from "../config";
import { requestJson } from "./httpHelpers";

const url = `${API_BASE_URL}/mailings`;

export function scheduleMailing(body) {
  return requestJson(url, { method: "POST", body }, "No se pudo registrar el envío");
}

export function getMailingSummary() {
  return requestJson(`${url}/summary`, {}, "No se pudo cargar el resumen de envíos");
}

export function getMailings(page) {
  return requestJson(`${url}?page=${page}`, {}, "No se pudo cargar el historial");
}

export function getMailing(jobId) {
  return requestJson(`${url}/${jobId}`, {}, "No se pudo cargar el envío");
}

export function getMailingRecipients(jobId, page) {
  return requestJson(
    `${url}/${jobId}/recipients?page=${page}`, {}, "No se pudieron cargar los destinatarios"
  );
}

export function cancelMailing(jobId) {
  return requestJson(`${url}/${jobId}/cancel`, { method: "POST" }, "No se pudo cancelar el envío");
}
