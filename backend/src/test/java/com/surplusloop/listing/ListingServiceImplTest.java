package com.surplusloop.listing;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.file.FileStorageService;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.contracts.user.UserSummary;
import com.surplusloop.listing.api.dto.CreateListingRequest;
import com.surplusloop.listing.api.dto.UpdateListingRequest;
import com.surplusloop.listing.application.ListingMapper;
import com.surplusloop.listing.application.ListingServiceImpl;
import com.surplusloop.listing.domain.*;
import com.surplusloop.listing.infrastructure.ListingRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ListingServiceImplTest {

    @Mock private ListingRepository listingRepository;
    @Mock private StockService stockService;
    @Mock private FileStorageService fileStorageService;
    @Mock private AuditService auditService;
    @Mock private CurrentUserProvider currentUserProvider;
    @Mock private UserQueryService userQueryService;
    @Mock private ApplicationEventPublisher eventPublisher;

    private ListingServiceImpl service;
    private final Clock fixedClock = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        ListingMapper mapper = new ListingMapper(new ListingStatusResolver(), userQueryService, fileStorageService);
        service = new ListingServiceImpl(listingRepository, stockService, fileStorageService,
                auditService, currentUserProvider, userQueryService, mapper, eventPublisher, fixedClock);
    }

    @Test
    @DisplayName("TC-LST-09: İlan oluşturulduğunda StockService.initialize ve AuditService.record çağrılır")
    void createInitializesStockAndAudits() {
        CreateListingRequest req = new CreateListingRequest(
                "Ø16 B500C", "Açıklama", 16, SteelGrade.B500C, LengthType.STANDARD_12M,
                null, MaterialCondition.SURPLUS_CLEAN, true,
                new BigDecimal("10.000"), new BigDecimal("2.000"), new BigDecimal("21500.00"),
                "İzmir", "Bornova", "Adres", null, null, true);
        UserSummary seller = new UserSummary(2L, "Ahmet Yıldız", "s@t.test", 1L, "Yıldız İnşaat",
                "İzmir", Set.of(Role.SELLER), true);
        when(currentUserProvider.currentUserId()).thenReturn(2L);
        when(userQueryService.getSummary(2L)).thenReturn(seller);
        when(listingRepository.save(any(Listing.class))).thenAnswer(inv -> {
            Listing l = inv.getArgument(0);
            ReflectionTestUtils.setField(l, "id", 205L);
            return l;
        });
        when(stockService.get(205L))
                .thenReturn(new StockSnapshot(205L, new BigDecimal("10.000"), BigDecimal.ZERO, BigDecimal.ZERO));

        var response = service.create(req);

        assertThat(response.id()).isEqualTo(205L);
        verify(stockService).initialize(205L, new BigDecimal("10.000"));
        verify(auditService).record(eq(EntityType.LISTING), eq(205L), isNull(), eq("DRAFT"), eq(2L), anyString());
    }

    @Test
    @DisplayName("TC-LST-10: Başkasının ilanını yayınlamaya çalışmak 403 Forbidden fırlatır")
    void publishOtherUsersListingThrowsForbidden() {
        Listing listing = Listing.createDraft(2L, 1L, "Başlık", "Açıklama",
                new RebarSpecification(16, SteelGrade.B500C, LengthType.STANDARD_12M, null, MaterialCondition.SURPLUS_CLEAN, true),
                new BigDecimal("2.000"), new BigDecimal("21500.00"), "İzmir", "Bornova", null, null, null, true);
        ReflectionTestUtils.setField(listing, "id", 206L);
        when(listingRepository.findWithMediaById(206L)).thenReturn(Optional.of(listing));
        when(currentUserProvider.currentUserId()).thenReturn(99L);

        assertThatThrownBy(() -> service.publish(206L)).isInstanceOf(ForbiddenException.class);
    }

    @Test
    @DisplayName("TC-LST-11: Aktif rezervasyonlu ilanı geri çekme 409 HAS_ACTIVE_RESERVATIONS fırlatır")
    void withdrawWithActiveReservationThrowsConflict() {
        Listing listing = Listing.createDraft(2L, 1L, "Başlık", "Açıklama",
                new RebarSpecification(16, SteelGrade.B500C, LengthType.STANDARD_12M, null, MaterialCondition.SURPLUS_CLEAN, true),
                new BigDecimal("2.000"), new BigDecimal("21500.00"), "İzmir", "Bornova", null, null, null, true);
        ReflectionTestUtils.setField(listing, "id", 207L);
        listing.addPhoto(9001L);
        listing.transitionTo(ListingLifecycle.PUBLISHED);
        when(listingRepository.findWithMediaById(207L)).thenReturn(Optional.of(listing));
        when(currentUserProvider.currentUserId()).thenReturn(2L);
        when(stockService.get(207L))
                .thenReturn(new StockSnapshot(207L, new BigDecimal("10.000"), new BigDecimal("4.000"), BigDecimal.ZERO));

        assertThatThrownBy(() -> service.withdraw(207L))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("HAS_ACTIVE_RESERVATIONS");
    }

    @Test
    @DisplayName("TC-LST-12: DRAFT ilanı sahip veya admin dışındaki kullanıcı göremez (404)")
    void getDetailDraftByStrangerThrowsNotFound() {
        Listing listing = Listing.createDraft(2L, 1L, "Gizli Taslak", "Açıklama",
                new RebarSpecification(16, SteelGrade.B500C, LengthType.STANDARD_12M, null, MaterialCondition.SURPLUS_CLEAN, true),
                new BigDecimal("2.000"), new BigDecimal("21500.00"), "İzmir", "Bornova", null, null, null, false);
        ReflectionTestUtils.setField(listing, "id", 208L);
        when(listingRepository.findWithMediaById(208L)).thenReturn(Optional.of(listing));
        when(currentUserProvider.isAuthenticated()).thenReturn(true);
        when(currentUserProvider.currentUserId()).thenReturn(99L);
        when(currentUserProvider.hasRole(Role.ADMIN)).thenReturn(false);

        assertThatThrownBy(() -> service.getDetail(208L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("TC-LST-13: 9. fotoğraf eklemek 409 MAX_PHOTOS_EXCEEDED fırlatır")
    void addNinthPhotoThrowsConflict() {
        Listing listing = Listing.createDraft(2L, 1L, "Foto Test", "Açıklama",
                new RebarSpecification(16, SteelGrade.B500C, LengthType.STANDARD_12M, null, MaterialCondition.SURPLUS_CLEAN, true),
                new BigDecimal("2.000"), new BigDecimal("21500.00"), "İzmir", "Bornova", null, null, null, true);
        ReflectionTestUtils.setField(listing, "id", 209L);
        for (int i = 0; i < Listing.MAX_PHOTOS; i++) {
            listing.addPhoto(9000L + i);
        }
        when(listingRepository.findWithMediaById(209L)).thenReturn(Optional.of(listing));
        when(currentUserProvider.currentUserId()).thenReturn(2L);

        assertThatThrownBy(() -> service.addPhoto(209L, null))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("MAX_PHOTOS_EXCEEDED");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    @DisplayName("TC-LST-26: CLOSED ilana fotoğraf/belge eklerken dosya store çağrılmadan 409 fırlatır")
    void addMediaOnClosedListingThrowsBeforeStore() {
        Listing listing = Listing.createDraft(2L, 1L, "Kapalı İlan", "Açıklama",
                new RebarSpecification(16, SteelGrade.B500C, LengthType.STANDARD_12M, null, MaterialCondition.SURPLUS_CLEAN, true),
                new BigDecimal("2.000"), new BigDecimal("21500.00"), "İzmir", "Bornova", null, null, null, true);
        ReflectionTestUtils.setField(listing, "id", 210L);
        listing.transitionTo(ListingLifecycle.CLOSED);
        when(listingRepository.findWithMediaById(210L)).thenReturn(Optional.of(listing));
        when(currentUserProvider.currentUserId()).thenReturn(2L);

        assertThatThrownBy(() -> service.addPhoto(210L, null))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("INVALID_STATE_TRANSITION");
        assertThatThrownBy(() -> service.addDocument(210L, null, DocType.MILL_CERTIFICATE))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("INVALID_STATE_TRANSITION");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    @DisplayName("TC-LST-27: Fiyat güncellenince AuditService.record bir kez unitPriceTry mesajıyla çağrılır")
    void updatePriceRecordsAuditOnce() {
        Listing listing = Listing.createDraft(2L, 1L, "Başlık", "Açıklama",
                new RebarSpecification(16, SteelGrade.B500C, LengthType.STANDARD_12M, null, MaterialCondition.SURPLUS_CLEAN, true),
                new BigDecimal("2.000"), new BigDecimal("21500.00"), "İzmir", "Bornova", "Adres", null, null, true);
        ReflectionTestUtils.setField(listing, "id", 211L);
        when(listingRepository.findWithMediaById(211L)).thenReturn(Optional.of(listing));
        when(currentUserProvider.currentUserId()).thenReturn(2L);
        when(userQueryService.getSummary(2L)).thenReturn(new UserSummary(2L, "Ahmet Yıldız", "s@t.test", 1L, "Yıldız İnşaat", "İzmir", Set.of(Role.SELLER), true));
        when(stockService.get(211L))
                .thenReturn(new StockSnapshot(211L, new BigDecimal("10.000"), BigDecimal.ZERO, BigDecimal.ZERO));

        UpdateListingRequest req = new UpdateListingRequest(
                "Başlık", "Açıklama", 16, SteelGrade.B500C, LengthType.STANDARD_12M,
                null, MaterialCondition.SURPLUS_CLEAN, true,
                new BigDecimal("10.000"), new BigDecimal("2.000"), new BigDecimal("22000.00"),
                "İzmir", "Bornova", "Adres", null, null, true);

        service.update(211L, req);

        verify(auditService).record(EntityType.LISTING, 211L, "DRAFT", "DRAFT", 2L,
                "İlan güncellendi: unitPriceTry");
    }

    @Test
    @DisplayName("TC-LST-28: Hiçbir alan değişmeyince AuditService.record çağrılmaz")
    void updateWithoutChangesDoesNotRecordAudit() {
        Listing listing = Listing.createDraft(2L, 1L, "Başlık", "Açıklama",
                new RebarSpecification(16, SteelGrade.B500C, LengthType.STANDARD_12M, null, MaterialCondition.SURPLUS_CLEAN, true),
                new BigDecimal("2.000"), new BigDecimal("21500.00"), "İzmir", "Bornova", "Adres", null, null, true);
        ReflectionTestUtils.setField(listing, "id", 212L);
        when(listingRepository.findWithMediaById(212L)).thenReturn(Optional.of(listing));
        when(currentUserProvider.currentUserId()).thenReturn(2L);
        when(userQueryService.getSummary(2L)).thenReturn(new UserSummary(2L, "Ahmet Yıldız", "s@t.test", 1L, "Yıldız İnşaat", "İzmir", Set.of(Role.SELLER), true));
        when(stockService.get(212L))
                .thenReturn(new StockSnapshot(212L, new BigDecimal("10.000"), BigDecimal.ZERO, BigDecimal.ZERO));

        UpdateListingRequest req = new UpdateListingRequest(
                "Başlık", "Açıklama", 16, SteelGrade.B500C, LengthType.STANDARD_12M,
                null, MaterialCondition.SURPLUS_CLEAN, true,
                new BigDecimal("10.000"), new BigDecimal("2.000"), new BigDecimal("21500.00"),
                "İzmir", "Bornova", "Adres", null, null, true);

        service.update(212L, req);

        verify(auditService, never()).record(any(), any(), any(), any(), any(), any());
    }
}
