package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.dto.partner.CreateCustomerCommand;
import me.daejeong.andromeda.common.dto.partner.CustomerSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateCustomerCommand;

/** 고객 테스트 픽스처 */
public class CustomerFixture {

  // ========== Entity ==========

  /** 기본 고객 엔티티 생성 */
  public static Customer customer() {
    return Customer.builder()
        .code("CUST-001")
        .name("테스트 고객")
        .customerType("CORPORATE")
        .businessRegistrationNumber("123-45-67890")
        .contactName("홍길동")
        .contactEmail("customer@test.com")
        .contactPhone("010-1234-5678")
        .shippingAddress("서울시 강남구 테헤란로 123")
        .billingAddress("서울시 강남구 테헤란로 123")
        .notes("테스트 고객입니다")
        .createdBy(1L)
        .build();
  }

  /** ID가 설정된 고객 엔티티 생성 (ReflectionTestUtils 사용 필요) */
  public static Customer customerWithId(Long id) {
    return Customer.builder()
        .code("CUST-" + String.format("%03d", id))
        .name("고객 " + id)
        .customerType("CORPORATE")
        .contactEmail("customer" + id + "@test.com")
        .contactPhone("010-0000-000" + id)
        .createdBy(1L)
        .build();
  }

  /** 커스텀 고객 생성 */
  public static Customer customer(String code, String name) {
    return Customer.builder()
        .code(code)
        .name(name)
        .customerType("CORPORATE")
        .contactEmail(code.toLowerCase() + "@test.com")
        .contactPhone("010-0000-0000")
        .createdBy(1L)
        .build();
  }

  /** 두 번째 고객 */
  public static Customer secondCustomer() {
    return Customer.builder()
        .code("CUST-002")
        .name("두 번째 고객")
        .customerType("INDIVIDUAL")
        .contactEmail("customer2@test.com")
        .contactPhone("010-2222-2222")
        .shippingAddress("서울시 서초구")
        .createdBy(1L)
        .build();
  }

  // ========== Command ==========

  /** 고객 생성 커맨드 */
  public static CreateCustomerCommand createCustomerCommand() {
    return CreateCustomerCommand.builder()
        .code("CUST-001")
        .name("테스트 고객")
        .customerType("CORPORATE")
        .businessRegistrationNumber("123-45-67890")
        .contactName("홍길동")
        .contactEmail("customer@test.com")
        .contactPhone("010-1234-5678")
        .shippingAddress("서울시 강남구 테헤란로 123")
        .billingAddress("서울시 강남구 테헤란로 123")
        .notes("테스트 고객입니다")
        .build();
  }

  /** 커스텀 고객 생성 커맨드 */
  public static CreateCustomerCommand createCustomerCommand(String code, String name) {
    return CreateCustomerCommand.builder()
        .code(code)
        .name(name)
        .customerType("CORPORATE")
        .contactEmail(code.toLowerCase() + "@test.com")
        .contactPhone("010-0000-0000")
        .build();
  }

  /** 고객 수정 커맨드 */
  public static UpdateCustomerCommand updateCustomerCommand() {
    return UpdateCustomerCommand.builder()
        .name("수정된 고객")
        .customerType("INDIVIDUAL")
        .businessRegistrationNumber("987-65-43210")
        .contactName("김철수")
        .contactEmail("updated@test.com")
        .contactPhone("010-9999-9999")
        .shippingAddress("서울시 서초구 서초대로 456")
        .billingAddress("서울시 서초구 서초대로 456")
        .notes("수정된 고객입니다")
        .active(true)
        .build();
  }

  // ========== SearchCondition ==========

  /** 빈 검색 조건 */
  public static CustomerSearchCondition emptyCondition() {
    return CustomerSearchCondition.builder().build();
  }

  /** 이름으로 검색 */
  public static CustomerSearchCondition conditionByName(String name) {
    return CustomerSearchCondition.builder().name(name).build();
  }

  /** 활성 상태로 검색 */
  public static CustomerSearchCondition conditionByActive(Boolean active) {
    return CustomerSearchCondition.builder().active(active).build();
  }
}
