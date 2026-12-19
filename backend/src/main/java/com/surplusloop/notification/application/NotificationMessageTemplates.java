package com.surplusloop.notification.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Türkçe başlık/mesaj şablonları. Metin değişikliği yalnızca bu sınıfı etkiler. */
public final class NotificationMessageTemplates {

    private NotificationMessageTemplates() {}

    public record Text(String title, String message) {}

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static Text reservationCreated(BigDecimal quantityTon) {
        return new Text("Yeni rezervasyon talebi",
                "İlanınız için " + quantityTon.stripTrailingZeros().toPlainString() + " ton rezervasyon talebi geldi.");
    }

    public static Text reservationAccepted() {
        return new Text("Rezervasyonunuz kabul edildi", "Satıcı rezervasyon talebinizi kabul etti. Anlaşma önerisini bekleyin.");
    }

    public static Text reservationRejected(String reason) {
        return new Text("Rezervasyonunuz reddedildi", "Satıcı talebinizi reddetti." + reasonSuffix(reason));
    }

    public static Text reservationCancelled(String reason) {
        return new Text("Rezervasyon iptal edildi", "Bir rezervasyon iptal edildi." + reasonSuffix(reason));
    }

    public static Text reservationExpired() {
        return new Text("Rezervasyon süresi doldu", "Rezervasyonun süresi doldu ve miktar tekrar satışa açıldı.");
    }

    public static Text agreementProposed() {
        return new Text("Yeni satış anlaşması önerisi", "Satıcı size bir satış anlaşması önerdi. İnceleyip onaylayabilirsiniz.");
    }

    public static Text agreementConfirmed() {
        return new Text("Anlaşma onaylandı", "Alıcı satış anlaşmasını onayladı. Teslimatı planlayabilirsiniz.");
    }

    public static Text deliveryScheduled(LocalDate date) {
        return new Text("Teslimat planlandı", "Teslimat " + (date == null ? "yakında" : DATE.format(date)) + " tarihine planlandı.");
    }

    public static Text deliveryRecorded() {
        return new Text("Teslimat kaydedildi", "Satıcı teslimatı kanıtıyla kaydetti. Lütfen kontrol edip işlemi tamamlayın.");
    }

    public static Text transactionCompleted() {
        return new Text("İşlem tamamlandı", "Satış işlemi başarıyla tamamlandı.");
    }

    public static Text transactionCancelled(String reason) {
        return new Text("İşlem iptal edildi", "Satış işlemi iptal edildi." + reasonSuffix(reason));
    }

    public static Text accountSuspended() {
        return new Text("Hesabınız askıya alındı", "Hesabınız yönetici tarafından askıya alındı. Ayrıntı için yönetici ile iletişime geçin.");
    }

    private static String reasonSuffix(String reason) {
        return reason == null || reason.isBlank() ? "" : " Gerekçe: " + reason.trim();
    }
}
