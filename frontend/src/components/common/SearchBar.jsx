function SearchBar({
  value,
  onChange,
  placeholder = "Buscar..."
}) {
  return (
    <div className="search-bar">
      <span className="search-bar-icon">⌕</span>

      <input
        className="list-search"
        type="search"
        value={value}
        placeholder={placeholder}
        onChange={(event) => onChange(event.target.value)}
      />
    </div>
  );
}

export default SearchBar;