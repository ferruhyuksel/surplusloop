import type { CurrentUser, Role } from '../contracts';

const TOKEN_KEY = 'token';
const USER_KEY = 'currentUser';
const DEV_USER_KEY = 'devUser';

export interface DevUser {
  id: number;
  roles: Role[];
}

export function readToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function readStoredUser(): CurrentUser | null {
  return parse<CurrentUser>(localStorage.getItem(USER_KEY));
}

export function readDevUser(): DevUser | null {
  return parse<DevUser>(localStorage.getItem(DEV_USER_KEY));
}

export function saveSession(token: string, user: CurrentUser): void {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
  localStorage.removeItem(DEV_USER_KEY);
}

export function saveDevUser(user: CurrentUser): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
  localStorage.setItem(DEV_USER_KEY, JSON.stringify({ id: user.id, roles: user.roles } satisfies DevUser));
}

export function updateStoredUser(user: CurrentUser): void {
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function clearSession(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  localStorage.removeItem(DEV_USER_KEY);
}

function parse<T>(raw: string | null): T | null {
  if (!raw) return null;
  try {
    return JSON.parse(raw) as T;
  } catch {
    return null;
  }
}
