import axios, { AxiosError } from 'axios';
import type { ApiError } from '../contracts';
import { readDevUser, readToken } from '../auth/authStorage';

/**
 * Tüm modüllerin kullandığı axios istemcisi.
 * - JWT varsa `Authorization: Bearer ...`
 * - Yoksa ve dev modunda bir demo kullanıcı seçiliyse `X-Dev-User-Id` + `X-Dev-Roles` (Ek C.3)
 */
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL,
  headers: { 'Content-Type': 'application/json' },
});

apiClient.interceptors.request.use((config) => {
  const token = readToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
    return config;
  }
  const devUser = import.meta.env.DEV ? readDevUser() : null;
  if (devUser) {
    config.headers['X-Dev-User-Id'] = String(devUser.id);
    config.headers['X-Dev-Roles'] = devUser.roles.join(',');
  }
  return config;
});

/** JWT ile yapılan istek 401 dönerse yayınlanır; AuthProvider oturumu kapatır. */
export const AUTH_EXPIRED_EVENT = 'surplusloop:auth-expired';

apiClient.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    if (error instanceof AxiosError && error.response?.status === 401 && readToken()) {
      const isLoginCall = error.config?.url?.startsWith('/auth/') ?? false;
      if (!isLoginCall) window.dispatchEvent(new Event(AUTH_EXPIRED_EVENT));
    }
    return Promise.reject(error);
  },
);

/** Hata nesnesinden sunucunun ApiError'ını çıkarır (yoksa null). */
export function toApiError(error: unknown): ApiError | null {
  if (error instanceof AxiosError && error.response?.data && typeof error.response.data === 'object') {
    const data = error.response.data as Partial<ApiError>;
    if (typeof data.code === 'string' && typeof data.message === 'string') {
      return data as ApiError;
    }
  }
  return null;
}

/** İstek gönderilmeden istemcide yakalanan, mesajı kullanıcıya gösterilebilir hata (örn. dosya 5 MB'tan büyük). */
export class ClientValidationError extends Error {}

/** Kullanıcıya gösterilecek hata mesajı. */
export function errorMessage(error: unknown, fallback = 'Beklenmeyen bir hata oluştu.'): string {
  if (error instanceof ClientValidationError) return error.message;
  return toApiError(error)?.message ?? fallback;
}
