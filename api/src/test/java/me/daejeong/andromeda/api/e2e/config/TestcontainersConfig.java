package me.daejeong.andromeda.api.e2e.config;

import me.daejeong.andromeda.common.support.PasswordEncoder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Testcontainers PostgreSQL 설정.
 *
 * <p>특징:
 *
 * <ul>
 *   <li>{@code @ServiceConnection}: spring.datasource.* 자동 설정
 *   <li>{@code static}: 싱글톤 (전체 테스트에서 1회만 시작)
 *   <li>{@code withReuse(true)}: 로컬 개발 시 컨테이너 재사용
 * </ul>
 *
 * <p>로컬 재사용 설정: {@code ~/.testcontainers.properties}에 {@code testcontainers.reuse.enable=true} 추가
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

  @Bean
  @ServiceConnection
  static PostgreSQLContainer<?> postgresContainer() {
    return new PostgreSQLContainer<>("postgres:15-alpine")
        .withDatabaseName("andromeda_test")
        .withUsername("test")
        .withPassword("test")
        .withReuse(true);
  }

  /** 테스트용 PasswordEncoder (평문 사용) */
  @Bean
  PasswordEncoder passwordEncoder() {
    return new PasswordEncoder() {
      @Override
      public String encode(CharSequence rawPassword) {
        return rawPassword.toString();
      }

      @Override
      public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return rawPassword.toString().equals(encodedPassword);
      }
    };
  }
}
