import { useEffect, useState } from "react";
import { AuthContext } from "./AuthContext";
import { getCurrentUser, login } from "../services/authService";
import { setApiToken, logoutSession } from "../services/apiClient";
import { getTokenAuthorities, getTokenSubject } from "../utils/getTokenAuthorities";

function AuthProvider({ children }) {
  const [accessToken, setAccessToken] = useState(
  () => sessionStorage.getItem("accessToken")
);
useEffect(() => {
  function handleTokenChange(event) {
    setAccessToken(event.detail);
  }

  window.addEventListener("auth-token-changed", handleTokenChange);

  return () => {
    window.removeEventListener("auth-token-changed", handleTokenChange);
  };
}, []);

async function signIn(credentials) {
  const data = await login(credentials);

  setApiToken(data.accessToken);
  setAccessToken(data.accessToken);
}

async function signOut() {
  await logoutSession();
  setAccessToken(null);
}

const [profile, setProfile] = useState(null);

useEffect(() => {
  if (!accessToken) {
    setProfile(null);
    return;
  }

  let ignore = false;

  async function loadProfile() {
    try {
      const me = await getCurrentUser();
      if (!ignore) {
        setProfile(me);
      }
    } catch {
      // Si la sesión sigue válida, se conservan los permisos ya cargados.
    }
  }

  loadProfile();
  const timer = window.setInterval(loadProfile, 4000);
  window.addEventListener("focus", loadProfile);

  return () => {
    ignore = true;
    window.clearInterval(timer);
    window.removeEventListener("focus", loadProfile);
  };
}, [accessToken]);

const tokenAuthorities = getTokenAuthorities(accessToken);
const authorities = profile?.role
  ? [`ROLE_${profile.role}`, ...(profile.permissions ?? [])]
  : tokenAuthorities;

function hasPermission(permission) {
  return authorities.includes(permission);
}
  return (
    <AuthContext.Provider
      value={{
        accessToken,
        isAuthenticated: Boolean(accessToken),
        signIn,
        signOut,
        authorities,
        email: getTokenSubject(accessToken),
        hasPermission
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export default AuthProvider;