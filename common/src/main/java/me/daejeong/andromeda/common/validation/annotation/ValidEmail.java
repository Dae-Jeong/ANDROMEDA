package me.daejeong.andromeda.common.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.daejeong.andromeda.common.validation.constants.ValidationMessages;
import me.daejeong.andromeda.common.validation.validator.EmailValidator;

/**
 * 이메일 형식 검증 애노테이션
 *
 * <p>커스텀 메시지를 위한 이메일 검증
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EmailValidator.class)
public @interface ValidEmail {
  String message() default ValidationMessages.EMAIL;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
