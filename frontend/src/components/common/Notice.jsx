// Mensaje de exito o error. notice = { type: "success" | "error", text: "..." } o null.
function Notice({ notice }) {
  if (!notice?.text) {
    return null;
  }

  return (
    <p
      className={`notice notice-${notice.type}`}
      role={notice.type === "error" ? "alert" : "status"}
    >
      {notice.text}
    </p>
  );
}

export default Notice;
