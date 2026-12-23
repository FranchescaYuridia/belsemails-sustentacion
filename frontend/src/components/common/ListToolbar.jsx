import SearchBar from "./SearchBar";
import StatusFilter from "./StatusFilter";

import "../../styles/ListToolbar.css";

function ListToolbar({
  search,
  onSearchChange,
  status,
  onStatusChange
}) {
  return (
    <div className="list-toolbar">
      <SearchBar
        value={search}
        onChange={onSearchChange}
        placeholder="Buscar plantilla..."
      />

      <StatusFilter
        value={status}
        onChange={onStatusChange}
      />
    </div>
  );
}

export default ListToolbar;