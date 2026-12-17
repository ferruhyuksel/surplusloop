package com.surplusloop.listing.domain;

public enum LengthType {
    STANDARD_12M("Standart 12 m"),
    CUT_PIECES("Kesilmiş parça");

    private final String label;

    LengthType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
