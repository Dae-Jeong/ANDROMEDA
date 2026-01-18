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

      /** Given: ID가 1인 고객이 존재함 When: getCustomer(1L) 호출 Then: 해당 고객 정보 반환 */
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

      /** Given: ID가 999인 고객이 존재하지 않음 When: getCustomer(999L) 호출 Then: BusinessException 발생 */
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

      /** Given: 중복되지 않는 고객 코드를 가진 생성 커맨드 When: createCustomer() 호출 Then: 고객이 생성되고 정보가 반환됨 */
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

      /** Given: 이미 존재하는 고객 코드 "CUST-001" When: createCustomer() 호출 Then: BusinessException 발생 */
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

      /** Given: ID가 1인 고객이 존재함 When: updateCustomer() 호출 Then: 고객 정보가 수정되고 반환됨 */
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

      /** Given: ID가 999인 고객이 존재하지 않음 When: updateCustomer() 호출 Then: BusinessException 발생 */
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

      /** Given: ID가 1인 고객이 존재함 When: deleteCustomer() 호출 Then: 고객이 비활성화됨 (soft delete) */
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

      /** Given: ID가 999인 고객이 존재하지 않음 When: deleteCustomer() 호출 Then: BusinessException 발생 */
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
