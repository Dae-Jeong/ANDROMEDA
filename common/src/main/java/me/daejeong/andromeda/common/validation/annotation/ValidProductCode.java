package me.daejeong.andromeda.common.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.daejeong.andromeda.common.validation.constants.ValidationMessages;
import me.daejeong.andromeda.common.validation.validator.ProductCodeValidator;

/**
 * 제품 코드 형식 검증 애노테이션
 *
 * <p>형식: 최대 50자, 영문 대문자/숫자/하이픈
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ProductCodeValidator.class)
public @interface ValidProductCode {
  String message() default ValidationMessages.PRODUCT_CODE;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
