package me.daejeong.andromeda.common.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.daejeong.andromeda.common.validation.constants.ValidationMessages;
import me.daejeong.andromeda.common.validation.validator.BusinessNumberValidator;

/**
 * 사업자등록번호 형식 검증 애노테이션
 *
 * <p>형식: XXX-XX-XXXXX
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = BusinessNumberValidator.class)
public @interface ValidBusinessNumber {
  String message() default ValidationMessages.BUSINESS_NUMBER;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
