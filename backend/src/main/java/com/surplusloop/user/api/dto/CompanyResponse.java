package com.surplusloop.user.api.dto;

import com.surplusloop.user.domain.Company;
import com.surplusloop.user.domain.CompanyType;

public record CompanyResponse(Long id, String name, String taxNumber, String city, String phone, CompanyType companyType) {
    public static CompanyResponse from(Company c) {
        return c == null ? null
                : new CompanyResponse(c.getId(), c.getName(), c.getTaxNumber(), c.getCity(), c.getPhone(), c.getCompanyType());
    }
}
