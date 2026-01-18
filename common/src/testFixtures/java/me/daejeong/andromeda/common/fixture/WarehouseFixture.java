package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.inventory.Warehouse;
import me.daejeong.andromeda.common.dto.inventory.CreateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.UpdateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.WarehouseSearchCondition;

/** 창고 테스트 픽스처 */
public class WarehouseFixture {

  /** 기본 창고 엔티티 생성 */
  public static Warehouse warehouse() {
    return Warehouse.builder()
        .code("WH-001")
        .name("메인 창고")
        .address("서울시 강남구 테헤란로 123")
        .description("본사 물류 창고")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 코드 창고 생성 */
  public static Warehouse warehouse(String code, String name) {
    return Warehouse.builder()
        .code(code)
        .name(name)
        .address("서울시 강남구")
        .description("테스트 창고")
        .createdBy(1L)
        .build();
  }

  /** 두 번째 창고 엔티티 생성 */
  public static Warehouse secondWarehouse() {
    return Warehouse.builder()
        .code("WH-002")
        .name("부산 창고")
        .address("부산시 해운대구 센텀로 456")
        .description("부산 물류 창고")
        .createdBy(1L)
        .build();
  }

  /** 창고 생성 커맨드 */
  public static CreateWarehouseCommand createWarehouseCommand() {
    return new CreateWarehouseCommand("WH-NEW", "신규 창고", "서울시 송파구", "신규 물류 창고");
  }

  /** 창고 수정 커맨드 */
  public static UpdateWarehouseCommand updateWarehouseCommand() {
    return new UpdateWarehouseCommand("WH-001", "수정된 창고명", "서울시 강동구", "수정된 설명", true);
  }

  /** 창고 검색 조건 (전체) */
  public static WarehouseSearchCondition emptyCondition() {
    return new WarehouseSearchCondition(null, null, null, null);
  }

  /** 창고 검색 조건 (이름 검색) */
  public static WarehouseSearchCondition nameCondition(String name) {
    return new WarehouseSearchCondition(null, name, null, null);
  }

  /** 창고 검색 조건 (코드 검색) */
  public static WarehouseSearchCondition codeCondition(String code) {
    return new WarehouseSearchCondition(code, null, null, null);
  }
}
