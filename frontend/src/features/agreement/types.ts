export type AgreementStatus =
  | 'PROPOSED'
  | 'AGREED'
  | 'DELIVERY_SCHEDULED'
  | 'DELIVERED'
  | 'COMPLETED'
  | 'CANCELLED';

export type DeliveryMethod = 'SELLER_DELIVERS' | 'BUYER_PICKUP';

export type AgreementAction =
  | 'CONFIRM'
  | 'SCHEDULE_DELIVERY'
  | 'RECORD_DELIVERY'
  | 'COMPLETE'
  | 'CANCEL';

export interface DeliveryResponse {
  id: number;
  scheduledDate: string | null;
  carrierName: string | null;
  vehiclePlate: string | null;
  deliveredAt: string | null;
  deliveredQuantityTon: number | null;
  proofFileId: number | null;
  proofFileUrl: string | null;
  receiverName: string | null;
  notes: string | null;
}

export interface AgreementResponse {
  id: number;
  reservationId: number;
  listingId: number;
  listingTitle: string;
  sellerId: number;
  sellerName: string;
  sellerCompanyName: string | null;
  buyerId: number;
  buyerName: string;
  buyerCompanyName: string | null;
  quantityTon: number;
  unitPriceTry: number;
  totalAmountTry: number;
  deliveryMethod: DeliveryMethod;
  deliveryAddress: string | null;
  plannedDeliveryDate: string;
  terms: string | null;
  status: AgreementStatus;
  commissionStrategy: string | null;
  commissionParamsSnapshot: string | null;
  commissionAmountTry: number | null;
  commissionStatus: string | null;
  cancelReason: string | null;
  agreedAt: string | null;
  completedAt: string | null;
  createdAt: string;
  delivery: DeliveryResponse | null;
  allowedActions: AgreementAction[];
}

export interface ReservationDetail {
  id: number;
  listingId: number;
  listingTitle?: string;
  quantityTon: number;
  unitPriceSnapshot: number;
  status: string;
}

export interface ProposeAgreementRequest {
  unitPriceTry: number;
  deliveryMethod: DeliveryMethod;
  deliveryAddress?: string;
  plannedDeliveryDate: string;
  terms?: string;
}

export interface ScheduleDeliveryRequest {
  scheduledDate: string;
  carrierName: string;
  vehiclePlate: string;
}

export interface RecordDeliveryRequest {
  deliveredQuantityTon: number;
  receiverName: string;
  proofFileId: number;
  notes?: string;
}

export interface StoredFileInfo {
  id: number;
  originalName: string;
  contentType: string;
  sizeBytes: number;
}
