package me.daejeong.andromeda.api.e2e.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * E2E 테스트용 메타 어노테이션.
 *
 * <p>포함 설정:
 *
 * <ul>
 *   <li>{@code @SpringBootTest(RANDOM_PORT)}: 전체 컨텍스트 + 랜덤 포트
 *   <li>{@code @Import(TestcontainersConfig.class)}: PostgreSQL 컨테이너
 *   <li>{@code @ActiveProfiles("test")}: application-test.yml 사용
 * </ul>
 *
 * <p>사용 예시:
 *
 * <pre>{@code
 * @E2ETest
 * @DisplayName("구매/입고 E2E")
 * class PurchaseInboundE2ETest {
 *     @Autowired TestRestTemplate restTemplate;
 *     @Autowired TestDataManager testData;
 *     // ...
 * }
 * }</pre>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
public @interface E2ETest {}
