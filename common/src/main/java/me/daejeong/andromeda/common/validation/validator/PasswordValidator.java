package me.daejeong.andromeda.common.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import me.daejeong.andromeda.common.validation.annotation.ValidPassword;

/**
 * 비밀번호 검증 구현체
 *
 * <p>최소 8자 이상, 영문 대소문자, 숫자, 특수문자 중 3종 이상 포함
 */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || value.isBlank()) {
      return true; // null/blank는 @NotNull, @NotBlank에서 처리
    }

    // 최소 8자 체크
    if (value.length() < 8) {
      return false;
    }

    // 각 문자 종류 체크
    boolean hasLowerCase = false;
    boolean hasUpperCase = false;
    boolean hasDigit = false;
    boolean hasSpecial = false;

    for (char c : value.toCharArray()) {
      if (Character.isLowerCase(c)) hasLowerCase = true;
      else if (Character.isUpperCase(c)) hasUpperCase = true;
      else if (Character.isDigit(c)) hasDigit = true;
      else if ("!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(c) >= 0) hasSpecial = true;
    }

    // 3종 이상 포함 여부 체크
    int typeCount = 0;
    if (hasLowerCase) typeCount++;
    if (hasUpperCase) typeCount++;
    if (hasDigit) typeCount++;
    if (hasSpecial) typeCount++;

    return typeCount >= 3;
  }
}
