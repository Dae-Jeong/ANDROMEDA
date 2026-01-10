package me.daejeong.andromeda.common.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.daejeong.andromeda.common.validation.constants.ValidationMessages;
import me.daejeong.andromeda.common.validation.validator.UsernameValidator;

/**
 * 사용자 아이디 형식 검증 애노테이션
 *
 * <p>형식: 4-50자, 영문/숫자/언더스코어
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UsernameValidator.class)
public @interface ValidUsername {
  String message() default ValidationMessages.USERNAME;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
