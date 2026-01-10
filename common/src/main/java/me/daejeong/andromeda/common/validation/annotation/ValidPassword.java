package me.daejeong.andromeda.common.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.daejeong.andromeda.common.validation.constants.ValidationMessages;
import me.daejeong.andromeda.common.validation.validator.PasswordValidator;

/**
 * 비밀번호 형식 검증 애노테이션
 *
 * <p>형식: 최소 8자, 영문 대소문자, 숫자, 특수문자 중 3종 이상
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordValidator.class)
public @interface ValidPassword {
  String message() default ValidationMessages.PASSWORD;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
