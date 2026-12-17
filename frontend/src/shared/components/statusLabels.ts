export type ChipColor = 'default' | 'primary' | 'secondary' | 'success' | 'warning' | 'error' | 'info';

/** Durum kodu → Türkçe etiket + renk. Modüller yeni durum eklemek için Issue açar (shared-file). */
export const STATUS_LABELS: Record<string, { label: string; color: ChipColor }> = {
  // İlan (displayStatus)
  DRAFT: { label: 'Taslak', color: 'default' },
  AVAILABLE: { label: 'Müsait', color: 'success' },
  RESERVED: { label: 'Rezerve', color: 'warning' },
  SOLD: { label: 'Satıldı', color: 'secondary' },
  WITHDRAWN: { label: 'Yayından kalktı', color: 'default' },
  PUBLISHED: { label: 'Yayında', color: 'success' },
  CLOSED: { label: 'Kapandı', color: 'secondary' },
  // Rezervasyon
  PENDING: { label: 'Onay bekliyor', color: 'warning' },
  ACCEPTED: { label: 'Kabul edildi', color: 'info' },
  REJECTED: { label: 'Reddedildi', color: 'error' },
  CANCELLED: { label: 'İptal edildi', color: 'default' },
  EXPIRED: { label: 'Süresi doldu', color: 'default' },
  CONVERTED: { label: 'Anlaşmaya dönüştü', color: 'success' },
  // Anlaşma
  PROPOSED: { label: 'Önerildi', color: 'warning' },
  AGREED: { label: 'Anlaşıldı', color: 'info' },
  DELIVERY_SCHEDULED: { label: 'Teslimat planlandı', color: 'info' },
  DELIVERED: { label: 'Teslim edildi', color: 'primary' },
  COMPLETED: { label: 'Tamamlandı', color: 'success' },
  // Kullanıcı
  ACTIVE: { label: 'Aktif', color: 'success' },
  SUSPENDED: { label: 'Askıda', color: 'error' },
  // Komisyon
  ESTIMATED: { label: 'Tahmini', color: 'warning' },
  FINAL: { label: 'Kesin', color: 'success' },
  VOIDED: { label: 'İptal', color: 'default' },
};
