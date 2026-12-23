import { requestJson } from "./httpHelpers";
import { API_BASE_URL } from "../config";

const TAGS_URL = `${API_BASE_URL}/tags`;
const COMPANIES_URL = `${API_BASE_URL}/companies`;
const CONTACTS_URL = `${API_BASE_URL}/contacts`;
const ADVISORS_URL = `${API_BASE_URL}/sales-advisors`;
const RECIPIENTS_URL = `${API_BASE_URL}/recipients`;

// ---------- Etiquetas ----------

export function getTags() {
  return requestJson(TAGS_URL, {}, "No se pudieron cargar las etiquetas");
}

export function createTag(tagName) {
  return requestJson(
    TAGS_URL,
    { method: "POST", body: { tagName } },
    "No se pudo crear la etiqueta"
  );
}

export function updateTag(tagId, tagName) {
  return requestJson(
    `${TAGS_URL}/${tagId}`,
    { method: "PUT", body: { tagName } },
    "No se pudo actualizar la etiqueta"
  );
}

export function deleteTag(tagId) {
  return requestJson(
    `${TAGS_URL}/${tagId}`,
    { method: "DELETE" },
    "No se pudo eliminar la etiqueta"
  );
}

// ---------- Empresas ----------

export function getCompanies() {
  return requestJson(COMPANIES_URL, {}, "No se pudieron cargar las empresas");
}

export function createCompany(companyRequest) {
  return requestJson(
    COMPANIES_URL,
    { method: "POST", body: companyRequest },
    "No se pudo crear la empresa"
  );
}

export function updateCompany(companyId, companyRequest) {
  return requestJson(
    `${COMPANIES_URL}/${companyId}`,
    { method: "PUT", body: companyRequest },
    "No se pudo actualizar la empresa"
  );
}

export function deleteCompany(companyId) {
  return requestJson(
    `${COMPANIES_URL}/${companyId}`,
    { method: "DELETE" },
    "No se pudo eliminar la empresa"
  );
}

// ---------- Contactos ----------

export function getContacts() {
  return requestJson(CONTACTS_URL, {}, "No se pudieron cargar los contactos");
}

export function createContact(contactRequest) {
  return requestJson(
    CONTACTS_URL,
    { method: "POST", body: contactRequest },
    "No se pudo crear el contacto"
  );
}

export function updateContact(contactId, contactRequest) {
  return requestJson(
    `${CONTACTS_URL}/${contactId}`,
    { method: "PUT", body: contactRequest },
    "No se pudo actualizar el contacto"
  );
}

export function setEmailConsent(contactId, acceptsEmails) {
  return requestJson(
    `${CONTACTS_URL}/${contactId}/email-consent`,
    { method: "PATCH", body: { acceptsEmails } },
    "No se pudo actualizar la baja de correo"
  );
}

export function deleteContact(contactId) {
  return requestJson(
    `${CONTACTS_URL}/${contactId}`,
    { method: "DELETE" },
    "No se pudo eliminar el contacto"
  );
}

// ---------- Asesores comerciales ----------

export function getSalesAdvisors() {
  return requestJson(
    ADVISORS_URL,
    {},
    "No se pudieron cargar los asesores comerciales"
  );
}

// ---------- Seleccion de destinatarios ----------

// mode: "ANY" (alguna etiqueta) | "ALL" (todas las etiquetas)
// clientKind: "" (todos) | "COMPANY" | "INDIVIDUAL"
export function previewRecipients({ tagIds, mode, clientKind, salesAdvisorId }) {
  const params = new URLSearchParams();
  if (tagIds.length > 0) {
    params.set("tagIds", tagIds.join(","));
  }
  params.set("mode", mode);

  if (clientKind) {
    params.set("clientKind", clientKind);
  }

  if (salesAdvisorId) {
    params.set("salesAdvisorId", salesAdvisorId);
  }

  return requestJson(
    `${RECIPIENTS_URL}/preview?${params.toString()}`,
    {},
    "No se pudieron calcular los destinatarios"
  );
}

export function getPortfolio() {
  return requestJson(`${CONTACTS_URL}/portfolio`, {}, "No se pudieron cargar los contactos");
}
