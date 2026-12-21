package com.surplusloop.notification.application;

import com.surplusloop.common.PageResponse;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.notification.NotificationType;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.notification.api.dto.NotificationResponse;
import com.surplusloop.notification.domain.Notification;
import com.surplusloop.notification.domain.NotificationMessage;
import com.surplusloop.notification.infrastructure.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    static final int MAX_PAGE_SIZE = 50;

    private final NotificationRepository repository;
    private final NotificationChannelFactory channelFactory;
    private final CurrentUserProvider currentUser;

    /** Kasıtlı olarak @Transactional değil: kanal kayıtları kendi işlemlerinde; tekrar (unique) hatası yutulur. */
    @Override
    public boolean notify(Long recipientId, NotificationType type, String title, String message, String link, String refKey) {
        if (refKey != null && repository.existsByRecipientIdAndRefKey(recipientId, refKey)) return false;
        NotificationMessage msg = new NotificationMessage(recipientId, type, title, message, link, refKey);
        try {
            channelFactory.channelsFor(type).forEach(c -> c.send(msg));
            return true;
        } catch (DataIntegrityViolationException e) {
            log.debug("Tekrar bildirim atlandı (recipient={}, ref={})", recipientId, refKey);
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> listMine(boolean unreadOnly, int page, int size) {
        if (page < 0) throw new ValidationException("page negatif olamaz");
        if (size < 1 || size > MAX_PAGE_SIZE) throw new ValidationException("size 1 ile " + MAX_PAGE_SIZE + " arasında olmalı");
        Long me = currentUser.currentUserId();
        PageRequest pageable = PageRequest.of(page, size);
        var result = unreadOnly
                ? repository.findByRecipientIdAndReadFalseOrderByCreatedAtDescIdDesc(me, pageable)
                : repository.findByRecipientIdOrderByCreatedAtDescIdDesc(me, pageable);
        return PageResponse.from(result, NotificationResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount() {
        return repository.countByRecipientIdAndReadFalse(currentUser.currentUserId());
    }

    @Override
    @Transactional
    public NotificationResponse markRead(Long id) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification " + id + " not found"));
        if (!n.getRecipientId().equals(currentUser.currentUserId()))
            throw new ForbiddenException("Bu bildirim size ait değil");
        n.setRead(true);
        return NotificationResponse.from(repository.save(n));
    }

    @Override
    @Transactional
    public int markAllRead() {
        return repository.markAllRead(currentUser.currentUserId());
    }
}
