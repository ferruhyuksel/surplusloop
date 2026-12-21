package com.surplusloop.contracts.notification;

/** Diğer modüllerin (ör. search) bildirim üretmek için kullandığı arayüz. Sahibi: Polat. */
public interface NotificationPublisher {
    /**
     * Bildirim üretir. {@code refKey} doluysa aynı alıcıya aynı refKey ile ikinci kez gönderilmez.
     * @return üretildiyse true, tekrar olduğu için atlandıysa false
     */
    boolean notify(Long recipientId, NotificationType type, String title, String message, String link, String refKey);
}
