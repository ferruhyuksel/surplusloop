// features/notification/types.ts — sahibi Polat
export type NotificationType =
  | 'LISTING_MATCH'
  | 'RESERVATION_CREATED' | 'RESERVATION_ACCEPTED' | 'RESERVATION_REJECTED' | 'RESERVATION_CANCELLED' | 'RESERVATION_EXPIRED'
  | 'AGREEMENT_PROPOSED' | 'AGREEMENT_CONFIRMED' | 'DELIVERY_SCHEDULED' | 'DELIVERY_RECORDED'
  | 'TRANSACTION_COMPLETED' | 'TRANSACTION_CANCELLED'
  | 'ACCOUNT_SUSPENDED';

export interface AppNotification {
  id: number;
  type: NotificationType;
  title: string;
  message: string;
  link: string | null;
  read: boolean;
  createdAt: string;
}
