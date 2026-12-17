/** VITE_USE_MOCKS=true ise feature api.ts dosyaları mocks.ts'den döner (Ek E.3). */
export const USE_MOCKS = import.meta.env.VITE_USE_MOCKS === 'true';

/** Mock cevaplarına gerçekçi gecikme eklemek için. */
export function mockResponse<T>(data: T, delayMs = 200): Promise<T> {
  return new Promise((resolve) => setTimeout(() => resolve(data), delayMs));
}
