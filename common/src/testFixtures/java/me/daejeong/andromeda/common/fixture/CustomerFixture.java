package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.partner.Customer;

/** 고객 테스트 픽스처 */
public class CustomerFixture {

  /** 기본 고객 엔티티 생성 */
  public static Customer customer() {
    return Customer.builder()
        .code("CUST-001")
        .name("테스트 고객")
        .customerType("CORPORATE")
        .contactEmail("customer@test.com")
        .contactPhone("010-1234-5678")
        .shippingAddress("서울시 강남구 테헤란로 123")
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
}
