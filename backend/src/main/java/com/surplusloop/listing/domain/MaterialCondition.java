package com.surplusloop.listing.domain;

public enum MaterialCondition {
    NEW_UNUSED("Yeni, kullanılmamış"),
    SURPLUS_CLEAN("Temiz şantiye/depo fazlası"),
    LIGHT_SURFACE_RUST("Hafif yüzey pası"),
    BENT_OR_CUT("Bükülmüş / kesilmiş");

    private final String label;

    MaterialCondition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
