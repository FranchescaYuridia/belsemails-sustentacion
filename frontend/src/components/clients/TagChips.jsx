function TagChips({ tags }) {
  if (!tags || tags.length === 0) {
    return <span className="clients-muted">Sin etiquetas</span>;
  }

  return (
    <div className="tag-chips">
      {tags.map((tag) => (
        <span className="tag-chip" key={tag.tagId}>
          {tag.tagName}
        </span>
      ))}
    </div>
  );
}

export default TagChips;
