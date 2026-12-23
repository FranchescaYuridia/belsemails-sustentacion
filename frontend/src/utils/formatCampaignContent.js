// Convierte texto plano en texto seguro para insertar dentro de HTML.
export function escapeHtml(value = "") {
  return value
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

export function formatCampaignContent(value = "") {
  const safeContent = escapeHtml(value);

  return safeContent
    .replace(
      /(https?:\/\/[^\s<]+)/g,
      '<a href="$1" target="_blank">$1</a>'
    )
    .replace(/\r?\n/g, "<br>");
}
