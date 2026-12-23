import { API_BASE_URL } from "../config";
import { requestJson } from "./httpHelpers";

const USERS_URL = `${API_BASE_URL}/users`;

export function getUsers() {
  return requestJson(USERS_URL, {}, "No se pudieron cargar los usuarios");
}

export function getRoles() {
  return requestJson(`${USERS_URL}/roles`, {}, "No se pudieron cargar los roles");
}

export function getPermissions() {
  return requestJson(`${USERS_URL}/permissions`, {}, "No se pudieron cargar los permisos");
}

export function createUser(user) {
  return requestJson(USERS_URL, { method: "POST", body: user }, "No se pudo crear la cuenta");
}

export function updateUser(userId, user) {
  return requestJson(
    `${USERS_URL}/${userId}`,
    { method: "PUT", body: user },
    "No se pudo actualizar la cuenta"
  );
}

export function deleteUser(userId) {
  return requestJson(
    `${USERS_URL}/${userId}`,
    { method: "DELETE" },
    "No se pudo eliminar la cuenta"
  );
}

export function updateRolePermissions(roleName, permissions) {
  return requestJson(
    `${USERS_URL}/roles/${roleName}/permissions`,
    { method: "PUT", body: { permissions } },
    "No se pudieron guardar los permisos"
  );
}
