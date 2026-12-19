package com.surplusloop.search.domain;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/** Specification deseni: her ölçüt küçük, birleştirilebilir bir parça (Polat). */
public final class ListingSearchSpecifications {

    private ListingSearchSpecifications() {}

    /** Her aramada geçerli: yayında ve müsait stoğu var. */
    public static Specification<ListingSearchRow> isSearchable() {
        return (root, q, cb) -> cb.and(
                cb.equal(root.get("lifecycle"), "PUBLISHED"),
                cb.greaterThan(root.<BigDecimal>get("availableTon"), BigDecimal.ZERO));
    }

    public static Specification<ListingSearchRow> textContains(String text) {
        return (root, q, cb) -> {
            // Her iki taraf da veritabanında lower() ile küçültülür: harf dönüşümü iki yanda aynı kuralı izler.
            var like = cb.lower(cb.literal("%" + escape(text.trim()) + "%"));
            return cb.or(
                    cb.like(cb.lower(root.get("title")), like, '\\'),
                    cb.like(cb.lower(cb.coalesce(root.<String>get("description"), "")), like, '\\'),
                    cb.like(cb.lower(root.get("sellerCompanyName")), like, '\\'));
        };
    }

    public static Specification<ListingSearchRow> diameterIn(List<Integer> values) {
        return (root, q, cb) -> root.get("diameterMm").in(values);
    }

    public static Specification<ListingSearchRow> gradeIs(String grade) {
        return (root, q, cb) -> cb.equal(cb.upper(root.get("steelGrade")), grade.toUpperCase(Locale.ROOT));
    }

    public static Specification<ListingSearchRow> conditionIn(List<String> values) {
        return (root, q, cb) -> root.get("materialCondition").in(values.stream().map(v -> v.toUpperCase(Locale.ROOT)).toList());
    }

    public static Specification<ListingSearchRow> lengthTypeIs(String type) {
        return (root, q, cb) -> cb.equal(cb.upper(root.get("lengthType")), type.toUpperCase(Locale.ROOT));
    }

    // AI-assisted: docs/ai-log/polat.md#AI-polat-06 (Türkçe harf tutarlılığı)
    public static Specification<ListingSearchRow> cityIs(String city) {
        return (root, q, cb) -> cb.equal(normalizedPlace(root, cb, "city"), ListingSearchCriteria.normalizePlace(city));
    }

    public static Specification<ListingSearchRow> districtIs(String district) {
        return (root, q, cb) -> cb.equal(normalizedPlace(root, cb, "district"), ListingSearchCriteria.normalizePlace(district));
    }

    /**
     * lower(translate(col, 'İI', 'iı')): Türkçe büyük İ/I'yı önce elle çevirir, sonra küçültür;
     * böylece sonuç {@link ListingSearchCriteria#normalizePlace} ile aynı olur.
     */
    private static Expression<String> normalizedPlace(Root<ListingSearchRow> root, CriteriaBuilder cb, String column) {
        return cb.lower(cb.function("translate", String.class,
                root.get(column), cb.literal("İI"), cb.literal("iı")));
    }

    public static Specification<ListingSearchRow> minAvailable(BigDecimal ton) {
        return (root, q, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("availableTon"), ton);
    }

    public static Specification<ListingSearchRow> maxPrice(BigDecimal price) {
        return (root, q, cb) -> cb.lessThanOrEqualTo(root.<BigDecimal>get("unitPriceTry"), price);
    }

    public static Specification<ListingSearchRow> hasCertificate() {
        return (root, q, cb) -> cb.isTrue(root.<Boolean>get("hasMillCertificate"));
    }

    /** Ölçütlerden tek bir Specification üretir; isSearchable her zaman eklenir. */
    public static Specification<ListingSearchRow> from(ListingSearchCriteria c) {
        Specification<ListingSearchRow> spec = isSearchable();
        if (c.q() != null && !c.q().isBlank()) spec = spec.and(textContains(c.q()));
        if (c.diameterMm() != null && !c.diameterMm().isEmpty()) spec = spec.and(diameterIn(c.diameterMm()));
        if (c.steelGrade() != null) spec = spec.and(gradeIs(c.steelGrade()));
        if (c.condition() != null && !c.condition().isEmpty()) spec = spec.and(conditionIn(c.condition()));
        if (c.lengthType() != null) spec = spec.and(lengthTypeIs(c.lengthType()));
        if (c.city() != null) spec = spec.and(cityIs(c.city()));
        if (c.district() != null) spec = spec.and(districtIs(c.district()));
        if (c.minAvailableTon() != null) spec = spec.and(minAvailable(c.minAvailableTon()));
        if (c.maxUnitPrice() != null) spec = spec.and(maxPrice(c.maxUnitPrice()));
        if (Boolean.TRUE.equals(c.hasMillCertificate())) spec = spec.and(hasCertificate());
        return spec;
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
