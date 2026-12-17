import { apiClient, ClientValidationError } from './client';
import { mockResponse, USE_MOCKS } from './mockMode';

/** Backend `StoredFileInfo` record'u (Ek B). */
export interface StoredFileInfo {
  id: number;
  originalName: string;
  contentType: string;
  sizeBytes: number;
}

/** Backend ile aynı sınırlar (LocalFileStorageService). Asıl kontrol sunucuda; bu sadece hızlı geri bildirim. */
export const MAX_FILE_BYTES = 5 * 1024 * 1024;
export const IMAGE_ACCEPT = 'image/jpeg,image/png';
export const DOCUMENT_ACCEPT = 'application/pdf';
const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'application/pdf'];

/** Dosya yüklenebilir değilse kullanıcıya gösterilecek mesajı, uygunsa null döner. */
export function validateFile(file: File): string | null {
  if (file.size === 0) return 'Dosya boş.';
  if (file.size > MAX_FILE_BYTES) return 'Dosya en fazla 5 MB olabilir.';
  if (!ALLOWED_TYPES.includes(file.type)) return 'Sadece JPEG, PNG veya PDF yüklenebilir.';
  return null;
}

let mockId = 9000;

/**
 * POST /api/files — dosyayı yükler, dönen `id`'yi kendi isteğinizde gönderin
 * (örn. ilan fotoğrafı, teslimat kanıtı). Hata mesajı için `errorMessage(err)`.
 *
 *   <FileUploadButton accept={IMAGE_ACCEPT} onSelected={(f) => upload.mutate(f)} />
 *   const upload = useMutation({ mutationFn: uploadFile, onSuccess: (info) => ... });
 */
export async function uploadFile(file: File): Promise<StoredFileInfo> {
  const problem = validateFile(file);
  if (problem) throw new ClientValidationError(problem);
  if (USE_MOCKS) {
    return mockResponse({ id: ++mockId, originalName: file.name, contentType: file.type, sizeBytes: file.size });
  }
  const form = new FormData();
  form.append('file', file);
  // Varsayılan JSON başlığı ezilmeli; yoksa axios FormData'yı JSON'a çevirir. Boundary'yi tarayıcı ekler.
  const { data } = await apiClient.post<StoredFileInfo>('/files', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return data;
}

/**
 * GET /api/files/{id} adresi — `<img src>` için. Görseller herkese açık; PDF belgeler giriş ister,
 * onları `<a href>` ile değil `downloadFile` ile açın (token header'la gider).
 */
export function fileUrl(fileId: number): string {
  return `${import.meta.env.VITE_API_URL}/files/${fileId}`;
}

/** Girişli indirme (PDF belgeler): token'lı istekle alır ve yeni sekmede açar. */
export async function downloadFile(fileId: number): Promise<void> {
  const { data } = await apiClient.get<Blob>(`/files/${fileId}`, { responseType: 'blob' });
  const url = URL.createObjectURL(data);
  window.open(url, '_blank', 'noopener');
  setTimeout(() => URL.revokeObjectURL(url), 60_000);
}
