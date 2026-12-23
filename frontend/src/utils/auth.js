const USER_TOKEN_KEY = 'campus_user_token';
const ADMIN_TOKEN_KEY = 'campus_admin_token';

/**
 * 解析 JWT Payload（支持 UTF-8 中文 nickname）
 */
export function parseJwtPayload(token) {
  if (!token || typeof token !== 'string') {
    return null;
  }
  try {
    const parts = token.split('.');
    if (parts.length !== 3) {
      return null;
    }
    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    const binary = atob(padded);
    const bytes = Uint8Array.from(binary, ch => ch.charCodeAt(0));
    const jsonStr = new TextDecoder('utf-8').decode(bytes);
    return JSON.parse(jsonStr);
  } catch (e) {
    return null;
  }
}

export function getUserToken() {
  return localStorage.getItem(USER_TOKEN_KEY) || '';
}

export function setUserToken(token) {
  if (token) {
    localStorage.setItem(USER_TOKEN_KEY, token);
  }
}

export function clearUserToken() {
  localStorage.removeItem(USER_TOKEN_KEY);
}

export function getAdminToken() {
  return localStorage.getItem(ADMIN_TOKEN_KEY) || '';
}

export function setAdminToken(token) {
  if (token) {
    localStorage.setItem(ADMIN_TOKEN_KEY, token);
  }
}

export function clearAdminToken() {
  localStorage.removeItem(ADMIN_TOKEN_KEY);
}

export function getCurrentUserId() {
  const payload = parseJwtPayload(getUserToken());
  return payload && payload.id != null ? String(payload.id) : '';
}

export function getCurrentUserNickname() {
  const payload = parseJwtPayload(getUserToken());
  return payload && payload.nickname ? payload.nickname : '';
}

export function getCurrentAdminName() {
  const payload = parseJwtPayload(getAdminToken());
  return payload && payload.nickname ? payload.nickname : '';
}

export function getUploadHeaders() {
  const token = getUserToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
}
