package dev.werkstatt.leistung;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Die Dauer in Minuten muss ein Vielfaches von 15 sein. {@code null} gilt als gültig. */
@Documented
@Constraint(validatedBy = Viertelstundentakt.Validator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Viertelstundentakt {

    String message() default "Die Dauer muss in 15-Minuten-Schritten angegeben werden.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<Viertelstundentakt, Integer> {
        @Override
        public boolean isValid(Integer value, ConstraintValidatorContext context) {
            return value == null || value % 15 == 0;
        }
    }
}
