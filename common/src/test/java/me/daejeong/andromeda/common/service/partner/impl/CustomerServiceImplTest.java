package me.daejeong.andromeda.common.service.partner.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.partner.CustomerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("CustomerServiceImpl")
@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

  @InjectMocks private CustomerServiceImpl customerService;

  @Mock private CustomerRepository customerRepository;

  // ==================== getCustomer ====================

  @Nested
  @DisplayName("getCustomer 메서드는")
  class GetCustomer {

    @Nested
    @DisplayName("존재하는 고객 ID로 조회하면")
    class WithExistingId {

      /**
       * 고객 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 고객 ID로 조회 시 해당 고객의 상세 정보가 반환된다.
       *
       * <p>관점: 정상 흐름에서의 데이터 조회 및 DTO 변환 검증
       *
       * <p>Given: ID가 1인 고객이 존재함 (코드, 이름, 고객유형 정보 포함) When: getCustomer(1L) 호출 Then: 고객 ID, 코드, 이름,
       * 고객유형이 올바르게 반환됨
       */
      @Test
      @DisplayName("고객 정보를 반환한다")
      void returnsCustomerInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));

        // when
        var result = customerService.getCustomer(1L);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("CUST-001");
        assertThat(result.name()).isEqualTo("테스트 고객");
        assertThat(result.customerType()).isEqualTo("CORPORATE");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 고객 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 고객 단건 조회 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 고객 ID로 조회 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 접근 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 고객이 존재하지 않음 When: getCustomer(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(customerRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> customerService.getCustomer(999L))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createCustomer ====================

  @Nested
  @DisplayName("createCustomer 메서드는")
  class CreateCustomer {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 고객 생성 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 생성 커맨드로 새 고객을 등록한다.
       *
       * <p>관점: 고객 생성 시 엔티티 저장 및 감사 정보(createdBy) 설정 검증
       *
       * <p>Given: 중복되지 않는 고객 코드를 가진 생성 커맨드 When: createCustomer() 호출 Then: 고객이 생성되고 ID, 코드, 이름,
       * 고객유형 정보가 반환됨
       */
      @Test
      @DisplayName("고객을 생성하고 정보를 반환한다")
      void createsAndReturnsCustomerInfo() {
        // given
        var command = createCustomerCommand();
        var context = adminContext();

        given(customerRepository.existsByCode(command.code())).willReturn(false);
        given(customerRepository.save(any(Customer.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Customer.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = customerService.createCustomer(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.customerType()).isEqualTo(command.customerType());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Customer.class);
        then(customerRepository).should().save(captor.capture());
        var savedCustomer = captor.getValue();
        assertThat(savedCustomer.getCode()).isEqualTo(command.code());
        assertThat(savedCustomer.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 코드로 호출하면")
    class WithDuplicateCode {

      /**
       * 고객 생성 테스트 - 예외 케이스 (중복 코드)
       *
       * <p>시나리오: 이미 존재하는 고객 코드로 생성 시 예외가 발생한다.
       *
       * <p>관점: 고객 코드 유니크 제약 조건 검증
       *
       * <p>Given: 이미 존재하는 고객 코드 "CUST-001" When: createCustomer() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createCustomerCommand();
        var context = adminContext();

        given(customerRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> customerService.createCustomer(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateCustomer ====================

  @Nested
  @DisplayName("updateCustomer 메서드는")
  class UpdateCustomer {

    @Nested
    @DisplayName("존재하는 고객을 수정하면")
    class WithExistingCustomer {

      /**
       * 고객 수정 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 고객의 정보를 수정한다.
       *
       * <p>관점: 고객 정보 업데이트 및 변경된 데이터 반환 검증
       *
       * <p>Given: ID가 1인 고객이 존재함 When: updateCustomer() 호출 Then: 수정된 이름, 고객유형, 연락처 이메일이 반환됨
       */
      @Test
      @DisplayName("수정된 고객 정보를 반환한다")
      void updatesAndReturnsCustomerInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var command = updateCustomerCommand();
        var context = adminContext();

        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));

        // when
        var result = customerService.updateCustomer(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.customerType()).isEqualTo(command.customerType());
        assertThat(result.contactEmail()).isEqualTo(command.contactEmail());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 고객을 수정하면")
    class WithNonExistingCustomer {

      /**
       * 고객 수정 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 고객 ID로 수정 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 수정 시도 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 고객이 존재하지 않음 When: updateCustomer() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateCustomerCommand();
        var context = adminContext();

        given(customerRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> customerService.updateCustomer(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteCustomer ====================

  @Nested
  @DisplayName("deleteCustomer 메서드는")
  class DeleteCustomer {

    @Nested
    @DisplayName("존재하는 고객을 삭제하면")
    class WithExistingCustomer {

      /**
       * 고객 삭제 테스트 - 정상 케이스 (Soft Delete)
       *
       * <p>시나리오: 존재하는 고객을 삭제(비활성화)한다.
       *
       * <p>관점: Soft Delete 방식으로 active 플래그 변경 및 감사 정보(updatedBy) 설정 검증
       *
       * <p>Given: ID가 1인 활성 상태의 고객이 존재함 When: deleteCustomer() 호출 Then: 고객의 active 상태가 false로 변경되고
       * updatedBy가 설정됨
       */
      @Test
      @DisplayName("고객을 비활성화한다")
      void deactivatesCustomer() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var context = adminContext();

        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));

        // when
        customerService.deleteCustomer(1L, context);

        // then
        assertThat(customer.getActive()).isFalse();
        assertThat(customer.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 고객을 삭제하면")
    class WithNonExistingCustomer {

      /**
       * 고객 삭제 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 고객 ID로 삭제 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시도 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 고객이 존재하지 않음 When: deleteCustomer() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(customerRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> customerService.deleteCustomer(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
