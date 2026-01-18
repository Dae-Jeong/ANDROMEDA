package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("UnitServiceImpl")
@ExtendWith(MockitoExtension.class)
class UnitServiceImplTest {

  @InjectMocks private UnitServiceImpl unitService;

  @Mock private UnitRepository unitRepository;

  // ==================== getUnit ====================

  @Nested
  @DisplayName("getUnit 메서드는")
  class GetUnit {

    @Nested
    @DisplayName("존재하는 단위 코드로 조회하면")
    class WithExistingCode {

      /** Given: 코드가 "EA"인 단위가 존재함 When: getUnit("EA") 호출 Then: 해당 단위 정보 반환 */
      @Test
      @DisplayName("단위 정보를 반환한다")
      void returnsUnitInfo() {
        // given
        var unit = eaUnit();
        given(unitRepository.findById("EA")).willReturn(Optional.of(unit));

        // when
        var result = unitService.getUnit("EA");

        // then
        assertThat(result.code()).isEqualTo("EA");
        assertThat(result.name()).isEqualTo("개");
        assertThat(result.allowDecimal()).isFalse();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 단위 코드로 조회하면")
    class WithNonExistingCode {

      /**
       * Given: 코드가 "INVALID"인 단위가 존재하지 않음 When: getUnit("INVALID") 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(unitRepository.findById("INVALID")).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> unitService.getUnit("INVALID"))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createUnit ====================

  @Nested
  @DisplayName("createUnit 메서드는")
  class CreateUnit {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /** Given: 중복되지 않는 단위 코드를 가진 생성 커맨드 When: createUnit() 호출 Then: 단위가 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("단위를 생성하고 정보를 반환한다")
      void createsAndReturnsUnitInfo() {
        // given
        var command = createUnitCommand();
        var context = adminContext();

        given(unitRepository.existsByCode(command.code())).willReturn(false);
        given(unitRepository.save(any(Unit.class)))
            .willAnswer(invocation -> invocation.getArgument(0, Unit.class));

        // when
        var result = unitService.createUnit(command, context);

        // then
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.allowDecimal()).isEqualTo(command.allowDecimal());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Unit.class);
        then(unitRepository).should().save(captor.capture());
        var savedUnit = captor.getValue();
        assertThat(savedUnit.getCode()).isEqualTo(command.code());
        assertThat(savedUnit.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 코드로 호출하면")
    class WithDuplicateCode {

      /** Given: 이미 존재하는 단위 코드 When: createUnit() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createUnitCommand();
        var context = adminContext();

        given(unitRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> unitService.createUnit(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateUnit ====================

  @Nested
  @DisplayName("updateUnit 메서드는")
  class UpdateUnit {

    @Nested
    @DisplayName("존재하는 단위를 수정하면")
    class WithExistingUnit {

      /** Given: 코드가 "EA"인 단위가 존재함 When: updateUnit() 호출 Then: 단위 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 단위 정보를 반환한다")
      void updatesAndReturnsUnitInfo() {
        // given
        var unit = eaUnit();
        var command = updateUnitCommand();
        var context = adminContext();

        given(unitRepository.findById("EA")).willReturn(Optional.of(unit));

        // when
        var result = unitService.updateUnit("EA", command, context);

        // then
        assertThat(result.code()).isEqualTo("EA");
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.allowDecimal()).isEqualTo(command.allowDecimal());
        assertThat(result.description()).isEqualTo(command.description());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 단위를 수정하면")
    class WithNonExistingUnit {

      /** Given: 코드가 "INVALID"인 단위가 존재하지 않음 When: updateUnit() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateUnitCommand();
        var context = adminContext();

        given(unitRepository.findById("INVALID")).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> unitService.updateUnit("INVALID", command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteUnit ====================

  @Nested
  @DisplayName("deleteUnit 메서드는")
  class DeleteUnit {

    @Nested
    @DisplayName("존재하는 단위를 삭제하면")
    class WithExistingUnit {

      /** Given: 코드가 "EA"인 단위가 존재함 When: deleteUnit() 호출 Then: 단위가 비활성화됨 (soft delete) */
      @Test
      @DisplayName("단위를 비활성화한다")
      void deactivatesUnit() {
        // given
        var unit = eaUnit();
        var context = adminContext();

        given(unitRepository.findById("EA")).willReturn(Optional.of(unit));

        // when
        unitService.deleteUnit("EA", context);

        // then
        assertThat(unit.getActive()).isFalse();
        assertThat(unit.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 단위를 삭제하면")
    class WithNonExistingUnit {

      /** Given: 코드가 "INVALID"인 단위가 존재하지 않음 When: deleteUnit() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(unitRepository.findById("INVALID")).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> unitService.deleteUnit("INVALID", context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
