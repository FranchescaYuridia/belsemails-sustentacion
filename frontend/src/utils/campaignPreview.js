import { escapeHtml, formatCampaignContent } from "./formatCampaignContent";

// Reemplaza los marcadores {{...}} de una plantilla por datos de ejemplo para la vista previa.
// El nombre de la campaña se escapa igual que el contenido: es texto escrito por una persona,
// y si trae "<" o ">" no debe poder alterar el HTML de la vista previa.
export function fillPreviewPlaceholders(
  html,
  { campaignName, campaignContent }
) {
  return html
    .replaceAll(
      "{{CAMPAIGN_NAME}}",
      escapeHtml(campaignName || "Título de la campaña")
    )
    .replaceAll(
      "{{CAMPAIGN_CONTENT}}",
      formatCampaignContent(
        campaignContent || "Contenido de la campaña"
      )
    )
    .replaceAll("{{CONTACT_NAME}}", "Nombre del contacto")
    .replaceAll("{{COMPANY_NAME}}", "Nombre de la empresa")
    .replaceAll("{{CONTACT_EMAIL}}", "correo@ejemplo.com")
    .replaceAll("{{COMMERCIAL_EMAIL}}", "comercial@empresa.com")
    .replaceAll("{{USER_NAME}}", "Nombre del usuario");
}
