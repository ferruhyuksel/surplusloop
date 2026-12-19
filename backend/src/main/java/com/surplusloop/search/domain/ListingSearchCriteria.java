package com.surplusloop.search.domain;

import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.stock.StockSnapshot;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Arama ölçütleri. Hem {@link ListingSearchSpecifications} (SQL) hem {@code SearchCriteriaMatcher} (bellek)
 * aynı alanları aynı kurallarla yorumlar. {@code q} yalnızca arama ekranında kullanılır (kayıtlı aramada yok).
 */
public record ListingSearchCriteria(
        String q,
        List<Integer> diameterMm,
        String steelGrade,
        List<String> condition,
        String lengthType,
        String city,
        String district,
        BigDecimal minAvailableTon,
        BigDecimal maxUnitPrice,
        Boolean hasMillCertificate) {

    /** Bellekte değerlendirme: ilan yayında, stok müsait ve tüm dolu ölçütler sağlanıyor mu. */
    public boolean matches(ListingSummary listing, StockSnapshot stock) {
        if (listing.lifecycle() != ListingLifecycle.PUBLISHED) return false;
        if (stock.availableTon().signum() <= 0) return false;
        if (notEmpty(diameterMm) && !diameterMm.contains(listing.diameterMm())) return false;
        if (steelGrade != null && !steelGrade.equalsIgnoreCase(listing.steelGrade())) return false;
        if (notEmpty(condition) && condition.stream().noneMatch(c -> c.equalsIgnoreCase(listing.materialCondition()))) return false;
        if (lengthType != null && !lengthType.equalsIgnoreCase(listing.lengthType())) return false;
        if (city != null && !normalizePlace(city).equals(normalizePlace(listing.city()))) return false;
        if (district != null && !normalizePlace(district).equals(normalizePlace(listing.district()))) return false;
        if (minAvailableTon != null && stock.availableTon().compareTo(minAvailableTon) < 0) return false;
        if (maxUnitPrice != null && listing.unitPriceTry().compareTo(maxUnitPrice) > 0) return false;
        if (Boolean.TRUE.equals(hasMillCertificate) && !listing.hasMillCertificate()) return false;
        return true;
    }

    /** En az bir ölçüt dolu mu (kayıtlı arama kuralı). q sayılmaz. */
    public boolean hasAnyFilter() {
        return notEmpty(diameterMm) || steelGrade != null || notEmpty(condition) || lengthType != null
                || city != null || district != null || minAvailableTon != null || maxUnitPrice != null
                || Boolean.TRUE.equals(hasMillCertificate);
    }

    private static final Locale TR = Locale.forLanguageTag("tr");

    /**
     * Şehir/ilçe karşılaştırma kuralı: Türkçe kurallarla küçültür (İ→i, I→ı).
     * SQL tarafı ({@link ListingSearchSpecifications}) aynı kuralı {@code lower(translate(col,'İI','iı'))} ile uygular.
     */
    // AI-assisted: docs/ai-log/polat.md#AI-polat-06 (Türkçe harf tutarlılığı)
    public static String normalizePlace(String s) {
        return s == null ? null : s.trim().toLowerCase(TR);
    }

    private static boolean notEmpty(List<?> l) {
        return l != null && !l.isEmpty();
    }
}
