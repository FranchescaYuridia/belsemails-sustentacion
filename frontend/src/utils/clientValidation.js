const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function validateCompany({ ruc, companyName }) {
  const errors = {};

  if (!/^\d{11}$/.test(ruc.trim())) {
    errors.ruc = "El RUC debe tener exactamente 11 dígitos.";
  }

  if (!companyName.trim()) {
    errors.companyName = "El nombre de la empresa es obligatorio.";
  } else if (companyName.trim().length > 200) {
    errors.companyName = "El nombre no puede superar los 200 caracteres.";
  }

  return errors;
}

export function validateContact({
  contactName,
  contactEmail,
  contactType,
  clientKind,
  companyId,
  salesAdvisorId
}) {
  const errors = {};

  if (!contactName.trim()) {
    errors.contactName = "El nombre del contacto es obligatorio.";
  }

  if (!contactEmail.trim()) {
    errors.contactEmail = "El correo es obligatorio.";
  } else if (!EMAIL_PATTERN.test(contactEmail.trim())) {
    errors.contactEmail = "Escribe un correo válido.";
  }

  if (!contactType) {
    errors.contactType = "Selecciona el uso del correo.";
  }

  if (!clientKind) {
    errors.clientKind = "Selecciona si es empresa o contacto individual.";
  }

  if (clientKind === "COMPANY" && !companyId) {
    errors.companyId = "Selecciona la empresa.";
  }

  if (!salesAdvisorId) {
    errors.salesAdvisorId = "Selecciona el asesor comercial.";
  }

  return errors;
}

export function validateTagName(tagName) {
  if (!tagName.trim()) {
    return "El nombre de la etiqueta es obligatorio.";
  }

  if (tagName.trim().length > 100) {
    return "La etiqueta no puede superar los 100 caracteres.";
  }

  return "";
}
