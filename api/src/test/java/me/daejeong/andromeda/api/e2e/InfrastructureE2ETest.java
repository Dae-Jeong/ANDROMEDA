package me.daejeong.andromeda.api.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import me.daejeong.andromeda.api.e2e.config.E2ETest;
import me.daejeong.andromeda.api.e2e.support.TestDataManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * E2E 테스트 인프라 검증.
 *
 * <p>Testcontainers와 TestDataManager가 올바르게 동작하는지 확인합니다. 이 테스트는 Repository 레이어를 우회하고 직접
 * JdbcTemplate을 사용하여 인프라만 검증합니다.
 */
@E2ETest
@DisplayName("E2E 인프라 검증")
class InfrastructureE2ETest {

  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private TestDataManager testData;

  @BeforeEach
  void setUp() {
    testData.cleanUpAll();
  }

  @Test
  @DisplayName("Testcontainers PostgreSQL 연결 확인")
  void testcontainers_should_provide_postgresql_connection() {
    // Given & When: DB 연결 확인
    var result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);

    // Then: 정상 연결
    assertThat(result).isEqualTo(1);
  }

  @Test
  @DisplayName("JPA Entity DDL 생성 확인")
  void hibernate_should_create_tables() {
    // Given & When: 테이블 존재 확인
    var tableCount =
        jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*) FROM information_schema.tables
            WHERE table_schema = 'public'
            AND table_type = 'BASE TABLE'
            """,
            Integer.class);

    // Then: 테이블이 생성됨
    assertThat(tableCount).isGreaterThan(0);
  }

  @Test
  @DisplayName("TestDataManager 데이터 정리 확인")
  void testDataManager_should_clean_up_data() {
    // Given: 테스트 데이터 직접 삽입
    jdbcTemplate.update(
        "INSERT INTO unit (code, name, allow_decimal, active, created_at, created_by) VALUES (?, ?, ?, ?, NOW(), ?)",
        "TEST",
        "테스트",
        false,
        true,
        1L);

    var beforeCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM unit", Integer.class);
    assertThat(beforeCount).isGreaterThan(0);

    // When: 전체 정리
    testData.cleanUpAll();

    // Then: 데이터 삭제됨
    var afterCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM unit", Integer.class);
    assertThat(afterCount).isZero();
  }
}
