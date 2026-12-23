// Lista de etiquetas que se pueden activar o desactivar con un clic.
function TagPicker({ tags, selectedIds, onToggle }) {
  if (tags.length === 0) {
    return (
      <p className="clients-muted">
        Todavía no hay etiquetas. Crea algunas en la sección Etiquetas.
      </p>
    );
  }

  return (
    <div className="tag-picker">
      {tags.map((tag) => {
        const isSelected = selectedIds.includes(tag.tagId);

        return (
          <button
            key={tag.tagId}
            type="button"
            className={`tag-chip tag-chip-button ${
              isSelected ? "tag-chip-selected" : ""
            }`}
            aria-pressed={isSelected}
            onClick={() => onToggle(tag.tagId)}
          >
            {tag.tagName}
          </button>
        );
      })}
    </div>
  );
}

export default TagPicker;
