function StatusFilter({ value, onChange }) {
  return (
    <select
      className="status-filter"
      value={value}
      onChange={(event) => onChange(event.target.value)}
    >
      <option value="ALL">Todos los estados</option>
      <option value="READY">Lista</option>
      <option value="DRAFT">Borrador</option>
    </select>
  );
}

export default StatusFilter;