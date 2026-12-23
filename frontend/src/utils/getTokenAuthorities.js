function readTokenPayload(token) {
  if (!token) {
    return null;
  }

  try {
    const parts = token.split(".");
    if (parts.length !== 3) {
      return null;
    }

    const base64 = parts[1].replaceAll("-", "+").replaceAll("_", "/");
    const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, "=");
    const bytes = Uint8Array.from(atob(padded), (character) => character.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes));
  } catch {
    return null;
  }
}

export function getTokenAuthorities(token) {
  const payload = readTokenPayload(token);
  return Array.isArray(payload?.authorities)
    ? payload.authorities.filter((authority) => typeof authority === "string")
    : [];
}

export function getTokenSubject(token) {
  const payload = readTokenPayload(token);
  return typeof payload?.sub === "string" ? payload.sub : "";
}