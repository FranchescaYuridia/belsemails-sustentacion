export function validateCampaign({
  campaignName,
  subject,
  campaignContent,
  templateId
}) {
  const errors = {};

  if (!campaignName.trim()) {
    errors.campaignName =
      "El nombre de la campaña es obligatorio.";
  }

  if (!subject.trim()) {
    errors.subject =
      "El asunto es obligatorio.";
  }

  if (!templateId) {
    errors.templateId =
      "Selecciona una plantilla.";
  }

  if (!campaignContent.trim()) {
    errors.campaignContent =
      "El contenido de la campaña es obligatorio.";
  }

  return errors;
}