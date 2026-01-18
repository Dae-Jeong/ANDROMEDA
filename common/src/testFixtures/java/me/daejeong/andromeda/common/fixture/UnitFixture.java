package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CreateUnitCommand;
import me.daejeong.andromeda.common.dto.product.UnitInfo;
import me.daejeong.andromeda.common.dto.product.UpdateUnitCommand;

/** Unit 테스트 픽스처 */
public class UnitFixture {

  /** EA 단위 생성 */
  public static Unit eaUnit() {
    return Unit.builder()
        .code("EA")
        .name("개")
        .allowDecimal(false)
        .description("개수 단위")
        .createdBy(1L)
        .build();
  }

  /** KG 단위 생성 */
  public static Unit kgUnit() {
    return Unit.builder()
        .code("KG")
        .name("킬로그램")
        .allowDecimal(true)
        .description("무게 단위")
        .createdBy(1L)
        .build();
  }

  /** BOX 단위 생성 */
  public static Unit boxUnit() {
    return Unit.builder()
        .code("BOX")
        .name("박스")
        .allowDecimal(false)
        .description("박스 단위")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 단위 생성 */
  public static Unit unit(String code, String name, Boolean allowDecimal) {
    return Unit.builder().code(code).name(name).allowDecimal(allowDecimal).createdBy(1L).build();
  }

  /** EA UnitInfo 생성 */
  public static UnitInfo eaUnitInfo() {
    return UnitInfo.builder()
        .code("EA")
        .name("개")
        .allowDecimal(false)
        .description("개수 단위")
        .active(true)
        .build();
  }

  /** KG UnitInfo 생성 */
  public static UnitInfo kgUnitInfo() {
    return UnitInfo.builder()
        .code("KG")
        .name("킬로그램")
        .allowDecimal(true)
        .description("무게 단위")
        .active(true)
        .build();
  }

  /** 단위 생성 커맨드 */
  public static CreateUnitCommand createUnitCommand() {
    return CreateUnitCommand.builder()
        .code("PCS")
        .name("조각")
        .allowDecimal(false)
        .description("조각 단위")
        .build();
  }

  /** 단위 수정 커맨드 */
  public static UpdateUnitCommand updateUnitCommand() {
    return UpdateUnitCommand.builder()
        .name("수정된 단위명")
        .allowDecimal(true)
        .description("수정된 설명")
        .active(true)
        .build();
  }
}
