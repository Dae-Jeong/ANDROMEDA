package me.daejeong.andromeda.common.support;

/**
 * 비밀번호 인코더 인터페이스
 *
 * <p>비밀번호 암호화 및 검증을 위한 인터페이스. api 모듈에서 Spring Security의 PasswordEncoder를 사용하여 구현체를 제공한다.
 */
public interface PasswordEncoder {

  /**
   * 원본 비밀번호를 암호화한다.
   *
   * @param rawPassword 원본 비밀번호
   * @return 암호화된 비밀번호
   */
  String encode(CharSequence rawPassword);

  /**
   * 원본 비밀번호와 암호화된 비밀번호가 일치하는지 확인한다.
   *
   * @param rawPassword 원본 비밀번호
   * @param encodedPassword 암호화된 비밀번호
   * @return 일치 여부
   */
  boolean matches(CharSequence rawPassword, String encodedPassword);
}
