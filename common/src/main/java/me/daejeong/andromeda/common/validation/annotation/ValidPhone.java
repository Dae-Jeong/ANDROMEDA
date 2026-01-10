package me.daejeong.andromeda.common.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.daejeong.andromeda.common.validation.constants.ValidationMessages;
import me.daejeong.andromeda.common.validation.validator.PhoneValidator;

/**
 * 전화번호 형식 검증 애노테이션
 *
 * <p>형식: 010-XXXX-XXXX
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PhoneValidator.class)
public @interface ValidPhone {
  String message() default ValidationMessages.PHONE;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
