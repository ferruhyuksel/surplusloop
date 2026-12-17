package com.surplusloop.listing.api.validation;

import com.surplusloop.listing.domain.RebarDiameter;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DiameterValidator implements ConstraintValidator<ValidDiameter, Integer> {

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return value == null || RebarDiameter.isValid(value);
    }
}
