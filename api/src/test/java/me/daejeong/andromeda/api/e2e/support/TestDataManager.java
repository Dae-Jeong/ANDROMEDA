package me.daejeong.andromeda.api.e2e.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * E2E 테스트 데이터 관리.
 *
 * <p>E2E 테스트는 {@code @Transactional} 롤백이 불가능하므로 직접 데이터를 관리합니다. 각 테스트 전에 {@code cleanUp()}을 호출하여
 * 트랜잭션 데이터를 정리합니다.
 *
 * <p>사용 예시:
 *
 * <pre>{@code
 * @BeforeEach
 * void setUp() {
 *     testData.cleanUp();
 * }
 * }</pre>
 */
@Component
public class TestDataManager {

  private final JdbcTemplate jdbcTemplate;

  public TestDataManager(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * 트랜잭션 데이터 삭제 (FK 역순).
   *
   * <p>마스터 데이터는 유지하고 트랜잭션 데이터만 삭제합니다. 테스트 간 격리를 보장합니다.
   */
  @Transactional
  public void cleanUp() {
    // Level 3: 알림
    truncate("notification");

    // Level 2-3: 출고 관련 (가장 하위)
    truncate("outbound_shipment_item");
    truncate("packing_task");
    truncate("picking_task");
    truncate("outbound_shipment");

    // Level 2-2: 판매 관련
    truncate("sales_order_allocation");
    truncate("sales_order_item");
    truncate("sales_order");

    // Level 2-1: 입고 관련
    truncate("inbound_receipt_item");
    truncate("inbound_receipt");

    // Level 2-0: 발주 관련
    truncate("purchase_suggestion");
    truncate("purchase_order_item");
    truncate("purchase_order");

    // Level 1: 재고 관련
    truncate("inventory_transaction");
    truncate("inventory");
    truncate("stock_level");
    truncate("lot");
  }

  /**
   * 전체 데이터 삭제 (마스터 포함).
   *
   * <p>테스트 스위트 전체 초기화 시 사용합니다. 일반적으로는 {@code cleanUp()}만 사용합니다.
   */
  @Transactional
  public void cleanUpAll() {
    cleanUp();

    // Level 1: 로케이션/창고
    truncate("location");
    truncate("warehouse");

    // Level 0: 파트너
    truncate("customer");
    truncate("supplier");

    // Level 0: 제품
    truncate("barcode");
    truncate("product_unit");
    truncate("product");
    truncate("category");
    truncate("unit");

    // Level 0: 사용자
    truncate("user_warehouse");
    truncate("notification_settings");
    truncate("notification_template");
    truncate("users");
    truncate("role_permission");
    truncate("role");
    truncate("permission");
    truncate("department");
  }

  private void truncate(String tableName) {
    jdbcTemplate.execute("TRUNCATE TABLE " + tableName + " CASCADE");
  }
}
