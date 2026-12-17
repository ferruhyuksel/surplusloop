package com.surplusloop.listing.domain;

public enum DocType {
    MILL_CERTIFICATE("Fabrika Test Sertifikası"),
    OWNERSHIP_PROOF("Sahiplik Belgesi / İrsaliye"),
    OTHER("Diğer");

    private final String label;

    DocType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
