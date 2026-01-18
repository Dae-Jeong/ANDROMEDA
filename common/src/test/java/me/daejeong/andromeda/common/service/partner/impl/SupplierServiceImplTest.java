package me.daejeong.andromeda.common.service.partner.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("SupplierServiceImpl")
@ExtendWith(MockitoExtension.class)
class SupplierServiceImplTest {

  @InjectMocks private SupplierServiceImpl supplierService;

  @Mock private SupplierRepository supplierRepository;

  // ==================== getSupplier ====================

  @Nested
  @DisplayName("getSupplier 메서드는")
  class GetSupplier {

    @Nested
    @DisplayName("존재하는 공급사 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 공급사가 존재함 When: getSupplier(1L) 호출 Then: 해당 공급사 정보 반환 */
      @Test
      @DisplayName("공급사 정보를 반환한다")
      void returnsSupplierInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        given(supplierRepository.findById(1L)).willReturn(Optional.of(supplier));

        // when
        var result = supplierService.getSupplier(1L);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("SUP-001");
        assertThat(result.name()).isEqualTo("테스트 공급사");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 공급사 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 공급사가 존재하지 않음 When: getSupplier(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(supplierRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> supplierService.getSupplier(999L))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createSupplier ====================

  @Nested
  @DisplayName("createSupplier 메서드는")
  class CreateSupplier {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /** Given: 중복되지 않는 공급사 코드를 가진 생성 커맨드 When: createSupplier() 호출 Then: 공급사가 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("공급사를 생성하고 정보를 반환한다")
      void createsAndReturnsSupplierInfo() {
        // given
        var command = createSupplierCommand();
        var context = adminContext();

        given(supplierRepository.existsByCode(command.code())).willReturn(false);
        given(supplierRepository.save(any(Supplier.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Supplier.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = supplierService.createSupplier(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Supplier.class);
        then(supplierRepository).should().save(captor.capture());
        var savedSupplier = captor.getValue();
        assertThat(savedSupplier.getCode()).isEqualTo(command.code());
        assertThat(savedSupplier.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 코드로 호출하면")
    class WithDuplicateCode {

      /** Given: 이미 존재하는 공급사 코드 "SUP-001" When: createSupplier() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createSupplierCommand();
        var context = adminContext();

        given(supplierRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> supplierService.createSupplier(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateSupplier ====================

  @Nested
  @DisplayName("updateSupplier 메서드는")
  class UpdateSupplier {

    @Nested
    @DisplayName("존재하는 공급사를 수정하면")
    class WithExistingSupplier {

      /** Given: ID가 1인 공급사가 존재함 When: updateSupplier() 호출 Then: 공급사 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 공급사 정보를 반환한다")
      void updatesAndReturnsSupplierInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var command = updateSupplierCommand();
        var context = adminContext();

        given(supplierRepository.findById(1L)).willReturn(Optional.of(supplier));

        // when
        var result = supplierService.updateSupplier(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.contactEmail()).isEqualTo(command.contactEmail());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 공급사를 수정하면")
    class WithNonExistingSupplier {

      /** Given: ID가 999인 공급사가 존재하지 않음 When: updateSupplier() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateSupplierCommand();
        var context = adminContext();

        given(supplierRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> supplierService.updateSupplier(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteSupplier ====================

  @Nested
  @DisplayName("deleteSupplier 메서드는")
  class DeleteSupplier {

    @Nested
    @DisplayName("존재하는 공급사를 삭제하면")
    class WithExistingSupplier {

      /** Given: ID가 1인 공급사가 존재함 When: deleteSupplier() 호출 Then: 공급사가 비활성화됨 (soft delete) */
      @Test
      @DisplayName("공급사를 비활성화한다")
      void deactivatesSupplier() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var context = adminContext();

        given(supplierRepository.findById(1L)).willReturn(Optional.of(supplier));

        // when
        supplierService.deleteSupplier(1L, context);

        // then
        assertThat(supplier.getActive()).isFalse();
        assertThat(supplier.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 공급사를 삭제하면")
    class WithNonExistingSupplier {

      /** Given: ID가 999인 공급사가 존재하지 않음 When: deleteSupplier() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(supplierRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> supplierService.deleteSupplier(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
