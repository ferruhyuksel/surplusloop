package com.surplusloop.notification.application;

import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.notification.domain.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** E-posta (dev'de MailHog). Hata olursa yalnızca loglar; asıl işlemi bozmaz. */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailNotificationChannel implements NotificationChannel {

    private final JavaMailSender mailSender;
    private final UserQueryService userQuery;

    @Override
    public void send(NotificationMessage m) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom("noreply@surplusloop.test");
            mail.setTo(userQuery.getSummary(m.recipientId()).email());
            mail.setSubject("[SurplusLoop] " + m.title());
            mail.setText(m.message() + (m.link() == null ? "" : "\n\nhttp://localhost:5173" + m.link()));
            mailSender.send(mail);
        } catch (RuntimeException e) {
            log.warn("E-posta gönderilemedi (recipient={}): {}", m.recipientId(), e.toString());
        }
    }
}
