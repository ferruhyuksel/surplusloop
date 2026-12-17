package com.surplusloop.listing.domain;

public enum SteelGrade {
    B420C("B420C"),
    B500C("B500C");

    private final String label;

    SteelGrade(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
