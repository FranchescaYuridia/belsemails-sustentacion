export const deliveryLabels = {
  PENDING: "Pendiente",
  SENDING: "En proceso",
  SENT: "Aceptado por SMTP",
  FAILED: "Rechazado",
  SKIPPED: "Excluido",
  CANCELLED: "Cancelado",
  REVIEW: "Por verificar"
};

export function dateLabel(value) {
  if (!value) return "—";
  return new Intl.DateTimeFormat("es-PE", { dateStyle: "medium", timeStyle: "short" }).format(new Date(value));
}

export function statusLabel(job) {
  if (job.sending || (job.pending && job.sent)) return "En proceso";
  if (job.pending) return new Date(job.scheduledAt) > new Date() ? "Programado" : "En cola";
  if (job.review) return "Por verificar";
  if (job.cancelled === job.total) return "Cancelado";
  return job.sent === job.total ? "Finalizado" : "Finalizado con incidencias";
}
