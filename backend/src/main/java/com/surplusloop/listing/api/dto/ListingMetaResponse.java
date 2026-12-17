package com.surplusloop.listing.api.dto;

import java.util.List;

public record ListingMetaResponse(
        List<Integer> diametersMm,
        List<OptionItem> steelGrades,
        List<OptionItem> lengthTypes,
        List<OptionItem> materialConditions,
        List<OptionItem> docTypes
) {
    public record OptionItem(String value, String label) {}
}
