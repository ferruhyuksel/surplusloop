package com.surplusloop.listing.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DiameterValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDiameter {
    String message() default "Geçersiz çap değeri. İzin verilen değerler: 8, 10, 12, 14, 16, 18, 20, 22, 25, 28, 32 mm.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
