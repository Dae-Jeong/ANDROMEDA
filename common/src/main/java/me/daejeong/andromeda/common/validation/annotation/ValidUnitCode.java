package me.daejeong.andromeda.common.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.daejeong.andromeda.common.validation.constants.ValidationMessages;
import me.daejeong.andromeda.common.validation.validator.UnitCodeValidator;

/**
 * 단위 코드 형식 검증 애노테이션
 *
 * <p>형식: 2-10자, 영문 대문자
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UnitCodeValidator.class)
public @interface ValidUnitCode {
  String message() default ValidationMessages.UNIT_CODE;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
