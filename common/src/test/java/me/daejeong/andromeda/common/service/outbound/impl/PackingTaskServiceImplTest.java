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
import me.daejeong.andromeda.common.domain.outbound.PackingTask;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.outbound.PackingTaskRepository;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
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

@DisplayName("PackingTaskServiceImpl")
@ExtendWith(MockitoExtension.class)
class PackingTaskServiceImplTest {

  @InjectMocks private PackingTaskServiceImpl packingTaskService;

  @Mock private PackingTaskRepository packingTaskRepository;
  @Mock private PickingTaskRepository pickingTaskRepository;

  // ==================== getPackingTasks ====================

  @Nested
  @DisplayName("getPackingTasks 메서드는")
  class GetPackingTasks {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getPackingTasks() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = PackingTaskSearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> packingTaskService.getPackingTasks(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getPackingTask ====================

  @Nested
  @DisplayName("getPackingTask 메서드는")
  class GetPackingTask {

    @Nested
    @DisplayName("존재하는 패킹 작업 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 패킹 작업이 존재함 When: getPackingTask(1L) 호출 Then: 해당 패킹 작업 정보 반환 */
      @Test
      @DisplayName("패킹 작업 정보를 반환한다")
      void returnsPackingTaskInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);
        var packingTask = packingTask(pickingTask, salesOrder);
        ReflectionTestUtils.setField(packingTask, "id", 1L);
        var context = adminContext();

        given(packingTaskRepository.findById(1L)).willReturn(Optional.of(packingTask));

        // when
        var result = packingTaskService.getPackingTask(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.taskNumber()).isEqualTo("PK-2024-001");
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.salesOrderId()).isEqualTo(1L);
        assertThat(result.pickingTaskId()).isEqualTo(1L);
        assertThat(result.priority()).isEqualTo(5);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 패킹 작업 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 패킹 작업이 존재하지 않음 When: getPackingTask(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(packingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> packingTaskService.getPackingTask(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createPackingTask ====================

  @Nested
  @DisplayName("createPackingTask 메서드는")
  class CreatePackingTask {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /** Given: 존재하는 피킹 작업 ID를 가진 생성 커맨드 When: createPackingTask() 호출 Then: 패킹 작업이 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("패킹 작업을 생성하고 정보를 반환한다")
      void createsAndReturnsPackingTaskInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);
        var command = createPackingTaskCommand(1L);
        var context = adminContext();

        given(pickingTaskRepository.findById(1L)).willReturn(Optional.of(pickingTask));
        given(packingTaskRepository.save(any(PackingTask.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, PackingTask.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = packingTaskService.createPackingTask(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.pickingTaskId()).isEqualTo(1L);
        assertThat(result.salesOrderId()).isEqualTo(1L);
        assertThat(result.priority()).isEqualTo(command.priority());
        assertThat(result.notes()).isEqualTo(command.notes());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(PackingTask.class);
        then(packingTaskRepository).should().save(captor.capture());
        var savedTask = captor.getValue();
        assertThat(savedTask.getPriority()).isEqualTo(command.priority());
        assertThat(savedTask.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 피킹 작업 ID로 호출하면")
    class WithNonExistingPickingTaskId {

      /** Given: 존재하지 않는 피킹 작업 ID 999 When: createPackingTask() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createPackingTaskCommand(999L);
        var context = adminContext();

        given(pickingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> packingTaskService.createPackingTask(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== assignPackingTask (미구현 유지) ====================

  @Nested
  @DisplayName("assignPackingTask 메서드는")
  class AssignPackingTask {

    /**
     * Given: 패킹 작업 ID, 할당 커맨드, 컨텍스트가 주어짐 When: assignPackingTask() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long packingTaskId = 1L;
      var command =
          me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand.builder()
              .packerId(1L)
              .build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> packingTaskService.assignPackingTask(packingTaskId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== startPackingTask (미구현 유지) ====================

  @Nested
  @DisplayName("startPackingTask 메서드는")
  class StartPackingTask {

    /**
     * Given: 패킹 작업 ID와 컨텍스트가 주어짐 When: startPackingTask() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long packingTaskId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> packingTaskService.startPackingTask(packingTaskId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== completePackingTask (미구현 유지) ====================

  @Nested
  @DisplayName("completePackingTask 메서드는")
  class CompletePackingTask {

    /**
     * Given: 패킹 작업 ID, 완료 커맨드, 컨텍스트가 주어짐 When: completePackingTask() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long packingTaskId = 1L;
      var command =
          me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand.builder().build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> packingTaskService.completePackingTask(packingTaskId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getMyPackingTasks (미구현 유지) ====================

  @Nested
  @DisplayName("getMyPackingTasks 메서드는")
  class GetMyPackingTasks {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getMyPackingTasks() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> packingTaskService.getMyPackingTasks(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
