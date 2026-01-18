package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.partner.Supplier;

/** 공급사 테스트 픽스처 */
public class SupplierFixture {

  /** 기본 공급사 엔티티 생성 */
  public static Supplier supplier() {
    return Supplier.builder()
        .code("SUP-001")
        .name("테스트 공급사")
        .businessRegistrationNumber("123-45-67890")
        .contactName("홍길동")
        .contactEmail("supplier@test.com")
        .contactPhone("010-1234-5678")
        .address("서울시 강남구 테헤란로 123")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 공급사 생성 */
  public static Supplier supplier(String code, String name) {
    return Supplier.builder()
        .code(code)
        .name(name)
        .contactEmail(code.toLowerCase() + "@test.com")
        .contactPhone("010-0000-0000")
        .createdBy(1L)
        .build();
  }

  /** 두 번째 공급사 */
  public static Supplier secondSupplier() {
    return Supplier.builder()
        .code("SUP-002")
        .name("두 번째 공급사")
        .businessRegistrationNumber("987-65-43210")
        .contactName("김철수")
        .contactEmail("supplier2@test.com")
        .contactPhone("010-2222-2222")
        .address("부산시 해운대구")
        .createdBy(1L)
        .build();
  }
}
