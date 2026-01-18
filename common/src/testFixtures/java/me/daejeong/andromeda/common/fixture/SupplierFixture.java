package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.dto.partner.CreateSupplierCommand;
import me.daejeong.andromeda.common.dto.partner.SupplierSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateSupplierCommand;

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

  // ========== Command ==========

  /** 공급사 생성 커맨드 */
  public static CreateSupplierCommand createSupplierCommand() {
    return CreateSupplierCommand.builder()
        .code("SUP-001")
        .name("테스트 공급사")
        .businessRegistrationNumber("123-45-67890")
        .contactName("홍길동")
        .contactEmail("supplier@test.com")
        .contactPhone("010-1234-5678")
        .address("서울시 강남구 테헤란로 123")
        .notes("테스트 공급사입니다")
        .build();
  }

  /** 커스텀 공급사 생성 커맨드 */
  public static CreateSupplierCommand createSupplierCommand(String code, String name) {
    return CreateSupplierCommand.builder()
        .code(code)
        .name(name)
        .contactEmail(code.toLowerCase() + "@test.com")
        .contactPhone("010-0000-0000")
        .build();
  }

  /** 공급사 수정 커맨드 */
  public static UpdateSupplierCommand updateSupplierCommand() {
    return UpdateSupplierCommand.builder()
        .name("수정된 공급사")
        .businessRegistrationNumber("987-65-43210")
        .contactName("김철수")
        .contactEmail("updated@test.com")
        .contactPhone("010-9999-9999")
        .address("서울시 서초구 서초대로 456")
        .notes("수정된 공급사입니다")
        .active(true)
        .build();
  }

  // ========== SearchCondition ==========

  /** 빈 검색 조건 */
  public static SupplierSearchCondition emptyCondition() {
    return SupplierSearchCondition.builder().build();
  }

  /** 이름으로 검색 */
  public static SupplierSearchCondition conditionByName(String name) {
    return SupplierSearchCondition.builder().name(name).build();
  }

  /** 활성 상태로 검색 */
  public static SupplierSearchCondition conditionByActive(Boolean active) {
    return SupplierSearchCondition.builder().active(active).build();
  }
}
