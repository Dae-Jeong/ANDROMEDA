package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.inventory.Warehouse;
import me.daejeong.andromeda.common.dto.inventory.CreateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLocationCommand;

/** 로케이션 테스트 픽스처 */
public class LocationFixture {

  /** 기본 로케이션 엔티티 생성 */
  public static Location location(Warehouse warehouse) {
    return Location.builder()
        .warehouse(warehouse)
        .code("A-01-01-01")
        .name("A구역 1통로 1선반 1층")
        .zone("A")
        .aisle("01")
        .rack("01")
        .level("01")
        .locationType("STORAGE")
        .description("일반 보관 로케이션")
        .createdBy(1L)
        .build();
  }

  /** 두 번째 로케이션 엔티티 생성 */
  public static Location secondLocation(Warehouse warehouse) {
    return Location.builder()
        .warehouse(warehouse)
        .code("B-01-01-01")
        .name("B구역 1통로 1선반 1층")
        .zone("B")
        .aisle("01")
        .rack("01")
        .level("01")
        .locationType("STORAGE")
        .description("보조 보관 로케이션")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 로케이션 생성 */
  public static Location location(Warehouse warehouse, String code, String locationType) {
    return Location.builder()
        .warehouse(warehouse)
        .code(code)
        .name(code + " 로케이션")
        .zone("A")
        .aisle("01")
        .rack("01")
        .level("01")
        .locationType(locationType)
        .description("테스트 로케이션")
        .createdBy(1L)
        .build();
  }

  /** 입고 로케이션 생성 */
  public static Location receivingLocation(Warehouse warehouse) {
    return Location.builder()
        .warehouse(warehouse)
        .code("R-01")
        .name("입고 구역")
        .zone("R")
        .locationType("RECEIVING")
        .description("입고 대기 로케이션")
        .createdBy(1L)
        .build();
  }

  /** 출고 로케이션 생성 */
  public static Location shippingLocation(Warehouse warehouse) {
    return Location.builder()
        .warehouse(warehouse)
        .code("S-01")
        .name("출고 구역")
        .zone("S")
        .locationType("SHIPPING")
        .description("출고 대기 로케이션")
        .createdBy(1L)
        .build();
  }

  /** 로케이션 생성 커맨드 */
  public static CreateLocationCommand createLocationCommand(Long warehouseId) {
    return new CreateLocationCommand(
        warehouseId, "B-01-01-01", "B구역 로케이션", "B", "01", "01", "01", "STORAGE", "신규 로케이션");
  }

  /** 로케이션 수정 커맨드 */
  public static UpdateLocationCommand updateLocationCommand() {
    return new UpdateLocationCommand(
        "A-01-01-01", "수정된 로케이션", "C", "02", "02", "02", "STAGING", "수정된 설명", true);
  }

  /** 로케이션 검색 조건 (전체) */
  public static LocationSearchCondition emptyCondition() {
    return new LocationSearchCondition(null, null, null, null, null, null);
  }

  /** 로케이션 검색 조건 (창고 ID) */
  public static LocationSearchCondition warehouseCondition(Long warehouseId) {
    return new LocationSearchCondition(warehouseId, null, null, null, null, null);
  }

  /** 로케이션 검색 조건 (타입) */
  public static LocationSearchCondition typeCondition(String locationType) {
    return new LocationSearchCondition(null, null, null, locationType, null, null);
  }
}
