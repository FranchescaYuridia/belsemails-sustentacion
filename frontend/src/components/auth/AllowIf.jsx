//Muestra los botones segun los permisos

import { useContext } from "react";
import { AuthContext } from "../../context/AuthContext";

function AllowIf({ permission, children }) {
  const { hasPermission } = useContext(AuthContext);
  const required = Array.isArray(permission) ? permission : [permission];

  return required.every((item) => hasPermission(item)) ? children : null;
}

export default AllowIf;
