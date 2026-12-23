export function validateTemplate({
  templateName,
  htmlStructure,
  status
}) {
  const errors = {};

  // El nombre es obligatorio siempre (tambien en borradores): la base de datos lo exige.
  if (!templateName.trim()) {
    errors.templateName = "El nombre de la plantilla es obligatorio.";
  }

  // Un borrador puede estar incompleto; las demas reglas solo aplican a plantillas listas.
  if (status !== "READY") {
    return errors;
  }

  if (!htmlStructure.trim()) {
    errors.htmlStructure =
      "Agrega algún elemento a la plantilla.";
  }

  if (!htmlStructure.includes("{{CAMPAIGN_NAME}}")) {
    errors.campaignTitle =
      "Agrega el título de la campaña.";
  }

  if (!htmlStructure.includes("{{CAMPAIGN_CONTENT}}")) {
    errors.campaignContent =
      "Agrega el contenido de la campaña.";
  }

  const personalVariables = [
    "CONTACT_NAME",
    "COMPANY_NAME",
    "CONTACT_EMAIL",
    "COMMERCIAL_EMAIL",
    "USER_NAME"
  ];

  const hasPersonalVariable = personalVariables.some(
    (variableName) =>
      htmlStructure.includes(`{{${variableName}}}`)
  );

  if (!hasPersonalVariable) {
    errors.variables =
      "Agrega al menos un dato personalizado del contacto o usuario.";
  }

  return errors;
}