package com.surplusloop.user.domain;

import com.surplusloop.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "companies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Company extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "tax_number", nullable = false, unique = true, length = 10)
    private String taxNumber;

    @Column(nullable = false, length = 50)
    private String city;

    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_type", nullable = false, length = 30)
    private CompanyType companyType;

    public Company(String name, String taxNumber, String city, String phone, CompanyType companyType) {
        this.name = name;
        this.taxNumber = taxNumber;
        this.city = city;
        this.phone = phone;
        this.companyType = companyType;
    }

    /** Vergi numarası değiştirilemez (şirket kimliği). */
    public void updateDetails(String name, String city, String phone, CompanyType companyType) {
        this.name = name;
        this.city = city;
        this.phone = phone;
        this.companyType = companyType;
    }
}
