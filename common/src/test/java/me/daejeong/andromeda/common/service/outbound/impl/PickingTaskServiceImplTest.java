package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.OutboundShipmentFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.PickingTask;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("PickingTaskServiceImpl")
@ExtendWith(MockitoExtension.class)
class PickingTaskServiceImplTest {

  @InjectMocks private PickingTaskServiceImpl pickingTaskService;

  @Mock private PickingTaskRepository pickingTaskRepository;
  @Mock private SalesOrderRepository salesOrderRepository;

  // ==================== getPickingTasks ====================

  @Nested
  @DisplayName("getPickingTasks 메서드는")
  class GetPickingTasks {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getPickingTasks() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = PickingTaskSearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> pickingTaskService.getPickingTasks(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getPickingTask ====================

  @Nested
  @DisplayName("getPickingTask 메서드는")
  class GetPickingTask {

    @Nested
    @DisplayName("존재하는 피킹 작업 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 피킹 작업이 존재함 When: getPickingTask(1L) 호출 Then: 해당 피킹 작업 정보 반환 */
      @Test
      @DisplayName("피킹 작업 정보를 반환한다")
      void returnsPickingTaskInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);
        var context = adminContext();

        given(pickingTaskRepository.findById(1L)).willReturn(Optional.of(pickingTask));

        // when
        var result = pickingTaskService.getPickingTask(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.taskNumber()).isEqualTo("PT-2024-001");
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.salesOrderId()).isEqualTo(1L);
        assertThat(result.priority()).isEqualTo(5);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 피킹 작업 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 피킹 작업이 존재하지 않음 When: getPickingTask(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(pickingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> pickingTaskService.getPickingTask(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createPickingTask ====================

  @Nested
  @DisplayName("createPickingTask 메서드는")
  class CreatePickingTask {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /** Given: 존재하는 판매 주문 ID를 가진 생성 커맨드 When: createPickingTask() 호출 Then: 피킹 작업이 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("피킹 작업을 생성하고 정보를 반환한다")
      void createsAndReturnsPickingTaskInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var command = createPickingTaskCommand(1L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(pickingTaskRepository.save(any(PickingTask.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, PickingTask.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = pickingTaskService.createPickingTask(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.salesOrderId()).isEqualTo(1L);
        assertThat(result.priority()).isEqualTo(command.priority());
        assertThat(result.notes()).isEqualTo(command.notes());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(PickingTask.class);
        then(pickingTaskRepository).should().save(captor.capture());
        var savedTask = captor.getValue();
        assertThat(savedTask.getPriority()).isEqualTo(command.priority());
        assertThat(savedTask.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 판매 주문 ID로 호출하면")
    class WithNonExistingSalesOrderId {

      /** Given: 존재하지 않는 판매 주문 ID 999 When: createPickingTask() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createPickingTaskCommand(999L);
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> pickingTaskService.createPickingTask(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== assignPickingTask (미구현 유지) ====================

  @Nested
  @DisplayName("assignPickingTask 메서드는")
  class AssignPickingTask {

    /**
     * Given: 피킹 작업 ID, 할당 커맨드, 컨텍스트가 주어짐 When: assignPickingTask() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long pickingTaskId = 1L;
      var command =
          me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand.builder()
              .pickerId(1L)
              .build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> pickingTaskService.assignPickingTask(pickingTaskId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== startPickingTask (미구현 유지) ====================

  @Nested
  @DisplayName("startPickingTask 메서드는")
  class StartPickingTask {

    /**
     * Given: 피킹 작업 ID와 컨텍스트가 주어짐 When: startPickingTask() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long pickingTaskId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> pickingTaskService.startPickingTask(pickingTaskId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== completePickingTask (미구현 유지) ====================

  @Nested
  @DisplayName("completePickingTask 메서드는")
  class CompletePickingTask {

    /**
     * Given: 피킹 작업 ID, 완료 커맨드, 컨텍스트가 주어짐 When: completePickingTask() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long pickingTaskId = 1L;
      var command =
          me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand.builder().build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> pickingTaskService.completePickingTask(pickingTaskId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getPickingTaskLots (미구현 유지) ====================

  @Nested
  @DisplayName("getPickingTaskLots 메서드는")
  class GetPickingTaskLots {

    /**
     * Given: 피킹 작업 ID와 컨텍스트가 주어짐 When: getPickingTaskLots() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long pickingTaskId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> pickingTaskService.getPickingTaskLots(pickingTaskId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getMyPickingTasks (미구현 유지) ====================

  @Nested
  @DisplayName("getMyPickingTasks 메서드는")
  class GetMyPickingTasks {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getMyPickingTasks() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> pickingTaskService.getMyPickingTasks(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
