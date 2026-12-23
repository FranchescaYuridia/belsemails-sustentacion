export const CONTACT_TYPE_LABELS = {
  COMMERCIAL: "Comercial (promociones)",
  BILLING: "Cobranza"
};

export const CLIENT_KIND_LABELS = {
  COMPANY: "Empresa",
  INDIVIDUAL: "Contacto individual"
};

// Valores ya guardados en campañas anteriores. El formulario ya no pide este dato.
export const CAMPAIGN_CATEGORY_LABELS = {
  BIENVENIDA: "Campaña de bienvenida",
  TECNOLOGICA: "Campaña tecnológica",
  ESCOLAR: "Campaña escolar",
  SALUD: "Campaña de salud",
  BELLEZA: "Campaña de belleza",
  EMPRESARIAL: "Campaña empresarial",
  GENERAL: "Campaña general"
};

export function companyLabel(name) {
  return name || "Sin empresa";
}

export function segmentTags(contact) {
  const seen = new Set();
  return [...(contact.tags ?? []), ...(contact.companyTags ?? [])].filter((tag) => {
    if (seen.has(tag.tagId)) {
      return false;
    }
    seen.add(tag.tagId);
    return true;
  });
}
