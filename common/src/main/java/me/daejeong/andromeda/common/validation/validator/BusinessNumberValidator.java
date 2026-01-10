package me.daejeong.andromeda.common.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;
import me.daejeong.andromeda.common.validation.annotation.ValidBusinessNumber;
import me.daejeong.andromeda.common.validation.constants.ValidationPatterns;

/** 사업자등록번호 검증 구현체 */
public class BusinessNumberValidator implements ConstraintValidator<ValidBusinessNumber, String> {

  private static final Pattern PATTERN = Pattern.compile(ValidationPatterns.BUSINESS_NUMBER);

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || value.isBlank()) {
      return true; // null/blank는 @NotNull, @NotBlank에서 처리
    }
    return PATTERN.matcher(value).matches();
  }
}
