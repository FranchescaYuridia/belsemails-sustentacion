import "../../styles/ConfirmModal.css";

function ConfirmModal({
  isOpen,
  message,
  onCancel,
  onConfirm
}) {
  if (!isOpen) {
    return null;
  }

  return (
    <div className="delete-modal-overlay">
      <div className="delete-modal">
        <p>{message}</p>

        <div className="delete-modal-actions">
          <button
            type="button"
            className="modal-cancel-button"
            onClick={onCancel}
          >
            Cancelar
          </button>

          <button
            type="button"
            className="modal-delete-button"
            onClick={onConfirm}
          >
            Eliminar
          </button>
        </div>
      </div>
    </div>
  );
}

export default ConfirmModal;