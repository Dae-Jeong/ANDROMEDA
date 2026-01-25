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

      /**
       * 공급사 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 공급사 ID로 조회 시 해당 공급사의 상세 정보가 반환된다.
       *
       * <p>관점: 정상 흐름에서의 데이터 조회 및 DTO 변환 검증
       *
       * <p>Given: ID가 1인 공급사가 존재함 (코드, 이름 정보 포함) When: getSupplier(1L) 호출 Then: 공급사 ID, 코드, 이름이
       * 올바르게 반환됨
       */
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

      /**
       * 공급사 단건 조회 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 공급사 ID로 조회 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 접근 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 공급사가 존재하지 않음 When: getSupplier(999L) 호출 Then: BusinessException 발생
       */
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

      /**
       * 공급사 생성 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 생성 커맨드로 새 공급사를 등록한다.
       *
       * <p>관점: 공급사 생성 시 엔티티 저장 및 감사 정보(createdBy) 설정 검증
       *
       * <p>Given: 중복되지 않는 공급사 코드를 가진 생성 커맨드 When: createSupplier() 호출 Then: 공급사가 생성되고 ID, 코드, 이름
       * 정보가 반환됨
       */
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

      /**
       * 공급사 생성 테스트 - 예외 케이스 (중복 코드)
       *
       * <p>시나리오: 이미 존재하는 공급사 코드로 생성 시 예외가 발생한다.
       *
       * <p>관점: 공급사 코드 유니크 제약 조건 검증
       *
       * <p>Given: 이미 존재하는 공급사 코드 "SUP-001" When: createSupplier() 호출 Then: BusinessException 발생
       */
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

      /**
       * 공급사 수정 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 공급사의 정보를 수정한다.
       *
       * <p>관점: 공급사 정보 업데이트 및 변경된 데이터 반환 검증
       *
       * <p>Given: ID가 1인 공급사가 존재함 When: updateSupplier() 호출 Then: 수정된 이름, 연락처 이메일이 반환됨
       */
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

      /**
       * 공급사 수정 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 공급사 ID로 수정 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 수정 시도 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 공급사가 존재하지 않음 When: updateSupplier() 호출 Then: BusinessException 발생
       */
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

      /**
       * 공급사 삭제 테스트 - 정상 케이스 (Soft Delete)
       *
       * <p>시나리오: 존재하는 공급사를 삭제(비활성화)한다.
       *
       * <p>관점: Soft Delete 방식으로 active 플래그 변경 및 감사 정보(updatedBy) 설정 검증
       *
       * <p>Given: ID가 1인 활성 상태의 공급사가 존재함 When: deleteSupplier() 호출 Then: 공급사의 active 상태가 false로
       * 변경되고 updatedBy가 설정됨
       */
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

      /**
       * 공급사 삭제 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 공급사 ID로 삭제 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시도 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 공급사가 존재하지 않음 When: deleteSupplier() 호출 Then: BusinessException 발생
       */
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
