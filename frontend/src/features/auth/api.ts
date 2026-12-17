// features/auth/api.ts — sahibi Ferruh
import { AxiosError, AxiosHeaders } from 'axios';
import { apiClient } from '../../shared/api/client';
import { mockResponse, USE_MOCKS } from '../../shared/api/mockMode';
import { readStoredUser } from '../../shared/auth/authStorage';
import { MOCK_PASSWORD, MOCK_PROFILES } from './mocks';
import type { AuthResponse, ChangePasswordPayload, LoginPayload, RegisterPayload, UpdateProfilePayload, UserProfile } from './types';

export async function login(payload: LoginPayload): Promise<AuthResponse> {
  if (USE_MOCKS) {
    const user = MOCK_PROFILES.find((u) => u.email === payload.email.trim().toLowerCase());
    if (!user || payload.password !== MOCK_PASSWORD) throw mockError(401, 'INVALID_CREDENTIALS', 'E-posta veya şifre hatalı.');
    return mockResponse({ token: `mock-token-${user.id}`, expiresInSeconds: 28800, user });
  }
  return (await apiClient.post<AuthResponse>('/auth/login', payload)).data;
}

export async function register(payload: RegisterPayload): Promise<AuthResponse> {
  if (USE_MOCKS) {
    const user: UserProfile = {
      id: 9999, fullName: payload.fullName, email: payload.email, companyName: payload.company.name,
      roles: payload.roles, status: 'ACTIVE', company: { id: 9999, ...payload.company },
    };
    return mockResponse({ token: 'mock-token-9999', expiresInSeconds: 28800, user });
  }
  return (await apiClient.post<AuthResponse>('/auth/register', payload)).data;
}

export async function getMe(): Promise<UserProfile> {
  if (USE_MOCKS) {
    const current = readStoredUser();
    return mockResponse(MOCK_PROFILES.find((u) => u.id === current?.id) ?? MOCK_PROFILES[0]);
  }
  return (await apiClient.get<UserProfile>('/users/me')).data;
}

export async function updateMe(payload: UpdateProfilePayload): Promise<UserProfile> {
  if (USE_MOCKS) {
    const me = await getMe();
    return mockResponse({
      ...me,
      fullName: payload.fullName,
      companyName: payload.company?.name ?? me.companyName,
      company: me.company && payload.company ? { ...me.company, ...payload.company } : me.company,
    });
  }
  return (await apiClient.put<UserProfile>('/users/me', payload)).data;
}

export async function changePassword(payload: ChangePasswordPayload): Promise<void> {
  if (USE_MOCKS) {
    if (payload.currentPassword !== MOCK_PASSWORD) throw mockError(400, 'WRONG_CURRENT_PASSWORD', 'Mevcut şifre hatalı.');
    return mockResponse(undefined);
  }
  await apiClient.put('/users/me/password', payload);
}

function mockError(status: number, code: string, message: string): AxiosError {
  const headers = new AxiosHeaders();
  return new AxiosError(message, String(status), { headers }, null, {
    status, statusText: code, headers, config: { headers },
    data: { timestamp: new Date().toISOString(), status, code, message, path: '', fieldErrors: [] },
  });
}
