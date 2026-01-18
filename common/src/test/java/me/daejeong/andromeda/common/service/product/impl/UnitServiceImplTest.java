package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CreateUnitCommand;
import me.daejeong.andromeda.common.dto.product.UpdateUnitCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("UnitServiceImpl")
@ExtendWith(MockitoExtension.class)
class UnitServiceImplTest {

  @InjectMocks private UnitServiceImpl unitService;

  @Mock private UnitRepository unitRepository;

  @Nested
  @DisplayName("getUnit 메서드는")
  class GetUnit {

    /** Given: 단위 코드 "EA"에 해당하는 단위가 존재함 When: getUnit("EA") 호출 Then: 단위 코드, 이름, 소수점 허용 여부 등 반환 */
    @Test
    @DisplayName("존재하는 코드로 조회하면 단위 정보를 반환한다")
    void success() {
      // given
      String unitCode = "EA";
      Unit unit = eaUnit();
      given(unitRepository.findById(unitCode)).willReturn(Optional.of(unit));

      // when
      var result = unitService.getUnit(unitCode);

      // then
      assertThat(result.code()).isEqualTo("EA");
      assertThat(result.name()).isEqualTo("개");
      assertThat(result.allowDecimal()).isFalse();
      then(unitRepository).should().findById(unitCode);
    }

    /**
     * Given: 단위 코드 "INVALID"에 해당하는 단위가 존재하지 않음 When: getUnit("INVALID") 호출 Then: PRODUCT_004 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 코드로 조회하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      String unitCode = "INVALID";
      given(unitRepository.findById(unitCode)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> unitService.getUnit(unitCode))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_004);
    }
  }

  @Nested
  @DisplayName("createUnit 메서드는")
  class CreateUnit {

    /** Given: 유효한 단위 생성 커맨드와 관리자 컨텍스트 When: createUnit() 호출 Then: 단위가 생성되고 상세 정보 반환 */
    @Test
    @DisplayName("유효한 정보로 단위를 생성한다")
    void success() {
      // given
      CreateUnitCommand command = createUnitCommand();
      ServiceContext context = adminContext();

      given(unitRepository.existsByCode(command.code())).willReturn(false);
      given(unitRepository.save(any(Unit.class)))
          .willAnswer(invocation -> invocation.getArgument(0));

      // when
      var result = unitService.createUnit(command, context);

      // then
      assertThat(result.code()).isEqualTo(command.code());
      assertThat(result.name()).isEqualTo(command.name());
      assertThat(result.allowDecimal()).isEqualTo(command.allowDecimal());
      then(unitRepository).should().save(any(Unit.class));
    }

    /** Given: 이미 존재하는 단위 코드로 생성 시도 When: createUnit() 호출 Then: COMMON_005 예외 발생 (중복) */
    @Test
    @DisplayName("중복된 코드로 생성하면 예외가 발생한다")
    void duplicateCode_throwsException() {
      // given
      CreateUnitCommand command = createUnitCommand();
      ServiceContext context = adminContext();
      given(unitRepository.existsByCode(command.code())).willReturn(true);

      // when & then
      assertThatThrownBy(() -> unitService.createUnit(command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.COMMON_005);
    }
  }

  @Nested
  @DisplayName("updateUnit 메서드는")
  class UpdateUnit {

    /**
     * Given: 단위 코드 "EA"에 해당하는 단위가 존재함 When: updateUnit("EA", command, context) 호출 Then: 단위 정보가 수정되고
     * 수정된 정보 반환
     */
    @Test
    @DisplayName("존재하는 단위를 수정한다")
    void success() {
      // given
      String unitCode = "EA";
      UpdateUnitCommand command = updateUnitCommand();
      ServiceContext context = adminContext();
      Unit unit = eaUnit();

      given(unitRepository.findById(unitCode)).willReturn(Optional.of(unit));

      // when
      var result = unitService.updateUnit(unitCode, command, context);

      // then
      assertThat(result.name()).isEqualTo(command.name());
      assertThat(result.allowDecimal()).isEqualTo(command.allowDecimal());
      assertThat(result.description()).isEqualTo(command.description());
    }

    /**
     * Given: 단위 코드 "INVALID"에 해당하는 단위가 존재하지 않음 When: updateUnit("INVALID", ...) 호출 Then:
     * PRODUCT_004 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 단위를 수정하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      String unitCode = "INVALID";
      UpdateUnitCommand command = updateUnitCommand();
      ServiceContext context = adminContext();
      given(unitRepository.findById(unitCode)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> unitService.updateUnit(unitCode, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_004);
    }
  }

  @Nested
  @DisplayName("deleteUnit 메서드는")
  class DeleteUnit {

    /**
     * Given: 단위 코드 "EA"에 해당하는 활성 단위가 존재함 When: deleteUnit("EA", context) 호출 Then: 단위가 비활성화됨 (active
     * = false)
     */
    @Test
    @DisplayName("존재하는 단위를 비활성화한다")
    void success() {
      // given
      String unitCode = "EA";
      ServiceContext context = adminContext();
      Unit unit = eaUnit();

      given(unitRepository.findById(unitCode)).willReturn(Optional.of(unit));

      // when
      unitService.deleteUnit(unitCode, context);

      // then
      assertThat(unit.getActive()).isFalse();
    }

    /**
     * Given: 단위 코드 "INVALID"에 해당하는 단위가 존재하지 않음 When: deleteUnit("INVALID", context) 호출 Then:
     * PRODUCT_004 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 단위를 삭제하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      String unitCode = "INVALID";
      ServiceContext context = adminContext();
      given(unitRepository.findById(unitCode)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> unitService.deleteUnit(unitCode, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_004);
    }
  }

  @Nested
  @DisplayName("getAllUnits 메서드는")
  class GetAllUnits {

    /** Given: 단위 2개 (EA, KG)가 존재함 When: getAllUnits() 호출 Then: 모든 단위 목록 반환 */
    @Test
    @DisplayName("모든 단위 목록을 반환한다")
    void success() {
      // given
      Unit ea = eaUnit();
      Unit kg = kgUnit();
      given(unitRepository.findAll()).willReturn(List.of(ea, kg));

      // when
      var result = unitService.getAllUnits();

      // then
      assertThat(result).hasSize(2);
      assertThat(result).extracting("code").containsExactly("EA", "KG");
    }

    /** Given: 등록된 단위가 없음 When: getAllUnits() 호출 Then: 빈 목록 반환 */
    @Test
    @DisplayName("단위가 없으면 빈 목록을 반환한다")
    void emptyList_success() {
      // given
      given(unitRepository.findAll()).willReturn(List.of());

      // when
      var result = unitService.getAllUnits();

      // then
      assertThat(result).isEmpty();
    }
  }
}
