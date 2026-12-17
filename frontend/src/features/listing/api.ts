import { apiClient } from '../../shared/api/client';
import type { ListingDetail, ListingDisplayStatus } from '../../shared/contracts';
import { mockListingMeta, mockListings } from './mocks';
import type { ListingFormValues, ListingMeta } from './types';

const useMocks = import.meta.env.VITE_USE_MOCKS === 'true';

export interface PhotoUploadResponse {
  id: number;
  url: string;
}

export interface DocumentUploadResponse {
  id: number;
  url: string;
  docType: string;
  name: string;
}

export async function fetchListingMeta(): Promise<ListingMeta> {
  if (useMocks) return mockListingMeta;
  const { data } = await apiClient.get<ListingMeta>('/listings/meta');
  return data;
}

export async function fetchListingDetail(id: number): Promise<ListingDetail> {
  if (useMocks) {
    const found = mockListings.find((item) => item.id === id);
    if (!found) throw new Error('İlan bulunamadı.');
    return found;
  }
  const { data } = await apiClient.get<ListingDetail>(`/listings/${id}`);
  return data;
}

export async function fetchMyListings(displayStatus?: ListingDisplayStatus): Promise<ListingDetail[]> {
  if (useMocks) {
    return mockListings.filter((item) => !displayStatus || item.displayStatus === displayStatus);
  }
  const { data } = await apiClient.get<ListingDetail[]>('/listings/mine', {
    params: displayStatus ? { displayStatus } : undefined,
  });
  return data;
}

export async function createListing(values: ListingFormValues): Promise<ListingDetail> {
  if (useMocks) {
    return {
      ...mockListings[0],
      id: Date.now(),
      title: values.title,
      description: values.description,
      diameterMm: values.diameterMm,
      steelGrade: values.steelGrade,
      lengthType: values.lengthType,
      avgLengthM: values.avgLengthM,
      materialCondition: values.materialCondition,
      hasMillCertificate: values.hasMillCertificate,
      unitPriceTry: values.unitPriceTry,
      minOrderTon: values.minOrderTon,
      availableTon: values.totalQuantityTon,
      city: values.city,
      district: values.district,
      addressLine: values.addressLine,
      displayStatus: 'DRAFT',
      stock: {
        listingId: Date.now(),
        totalTon: values.totalQuantityTon,
        reservedTon: 0,
        soldTon: 0,
        availableTon: values.totalQuantityTon,
      },
      photos: [],
      documents: [],
      allowedActions: ['EDIT', 'PUBLISH', 'DELETE'],
    };
  }
  const { data } = await apiClient.post<ListingDetail>('/listings', values);
  return data;
}

export async function updateListing(id: number, values: ListingFormValues): Promise<ListingDetail> {
  if (useMocks) return fetchListingDetail(id);
  const { data } = await apiClient.put<ListingDetail>(`/listings/${id}`, values);
  return data;
}

export async function deleteListing(id: number): Promise<void> {
  if (useMocks) return;
  await apiClient.delete(`/listings/${id}`);
}

export async function publishListing(id: number): Promise<ListingDetail> {
  if (useMocks) return { ...(await fetchListingDetail(id)), displayStatus: 'AVAILABLE' };
  const { data } = await apiClient.post<ListingDetail>(`/listings/${id}/publish`);
  return data;
}

export async function withdrawListing(id: number): Promise<ListingDetail> {
  if (useMocks) return { ...(await fetchListingDetail(id)), displayStatus: 'WITHDRAWN' };
  const { data } = await apiClient.post<ListingDetail>(`/listings/${id}/withdraw`);
  return data;
}

export async function republishListing(id: number): Promise<ListingDetail> {
  if (useMocks) return { ...(await fetchListingDetail(id)), displayStatus: 'AVAILABLE' };
  const { data } = await apiClient.post<ListingDetail>(`/listings/${id}/republish`);
  return data;
}

export async function uploadListingPhoto(listingId: number, file: File): Promise<PhotoUploadResponse> {
  if (useMocks) return { id: Date.now(), url: URL.createObjectURL(file) };
  const form = new FormData();
  form.append('file', file);
  const { data } = await apiClient.post<PhotoUploadResponse>(`/listings/${listingId}/photos`, form, { headers: { 'Content-Type': 'multipart/form-data' } });
  return data;
}

export async function deleteListingPhoto(listingId: number, photoId: number): Promise<void> {
  if (useMocks) return;
  await apiClient.delete(`/listings/${listingId}/photos/${photoId}`);
}

export async function uploadListingDocument(
  listingId: number,
  file: File,
  docType: string,
): Promise<DocumentUploadResponse> {
  if (useMocks) return { id: Date.now(), url: URL.createObjectURL(file), docType, name: file.name };
  const form = new FormData();
  form.append('file', file);
  const { data } = await apiClient.post<DocumentUploadResponse>(
    `/listings/${listingId}/documents`,
    form,
    { params: { docType }, headers: { 'Content-Type': 'multipart/form-data' } },
  );
  return data;
}
