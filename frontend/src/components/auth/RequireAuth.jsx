//Entra a las rutas con una sesion en React

import { useContext } from "react";
import { Navigate, Outlet } from "react-router";
import { AuthContext } from "../../context/AuthContext";

function RequireAuth() {
  const { isAuthenticated } = useContext(AuthContext);

  return isAuthenticated
    ? <Outlet />
    : <Navigate to="/login" replace />;
}

export default RequireAuth;