package com.surplusloop.listing.domain;

import java.util.List;
import java.util.Set;

public final class RebarDiameter {
    public static final List<Integer> ALLOWED_LIST = List.of(8, 10, 12, 14, 16, 18, 20, 22, 25, 28, 32);
    public static final Set<Integer> ALLOWED_SET = Set.copyOf(ALLOWED_LIST);

    private RebarDiameter() {
    }

    public static boolean isValid(Integer diameterMm) {
        return diameterMm != null && ALLOWED_SET.contains(diameterMm);
    }
}
