import type { FieldValues, Path, UseFormSetError } from 'react-hook-form';
import { toApiError } from './api/client';

/**
 * Sunucunun ApiError.fieldErrors listesini react-hook-form alanlarına yazar.
 * Eşleşen alan bulunduysa true döner (genel hata mesajı göstermeye gerek kalmaz).
 */
export function applyServerFieldErrors<T extends FieldValues>(error: unknown, setError: UseFormSetError<T>): boolean {
  const apiError = toApiError(error);
  if (!apiError || apiError.fieldErrors.length === 0) return false;
  apiError.fieldErrors.forEach((fe) => setError(fe.field as Path<T>, { type: 'server', message: fe.message }));
  return true;
}
