package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.OutboundShipmentFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UserFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.PickingTask;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.fixture.OutboundShipmentFixture;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import me.daejeong.andromeda.common.repository.user.UserRepository;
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
  @Mock private UserRepository userRepository;

  // ==================== getPickingTasks ====================

  @Nested
  @DisplayName("getPickingTasks 메서드는")
  class GetPickingTasks {

    @Nested
    @DisplayName("피킹 작업 데이터가 없을 때")
    class WithNoData {

      /**
       * 피킹 작업 목록 조회 - 빈 결과
       *
       * <p>시나리오: 피킹 작업 데이터가 없는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 데이터가 없을 때 빈 리스트를 반환하는지 검증
       *
       * <p>Given: 피킹 작업 데이터가 없음 When: getPickingTasks() 호출 Then: 빈 리스트 반환
       */
      @Test
      @DisplayName("빈 리스트를 반환한다")
      void returnsEmptyList() {
        // given
        PickingTaskSearchCondition condition = OutboundShipmentFixture.emptyPickingTaskCondition();
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        given(pickingTaskRepository.findAll()).willReturn(List.of());

        // when
        var result = pickingTaskService.getPickingTasks(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("피킹 작업 데이터가 있을 때")
    class WithData {

      /**
       * 피킹 작업 목록 조회 - 결과 있음
       *
       * <p>시나리오: 피킹 작업 데이터가 존재하는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 저장된 피킹 작업 데이터가 올바르게 Info DTO로 변환되어 반환되는지 검증
       *
       * <p>Given: 2개의 피킹 작업 데이터가 존재함 When: getPickingTasks() 호출 Then: 2개의 피킹 작업 정보가 담긴 리스트 반환
       */
      @Test
      @DisplayName("피킹 작업 목록을 반환한다")
      void returnsPickingTaskList() {
        // given
        PickingTaskSearchCondition condition = OutboundShipmentFixture.emptyPickingTaskCondition();
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask1 = pickingTask(salesOrder, "PT-2024-001");
        ReflectionTestUtils.setField(pickingTask1, "id", 1L);
        var pickingTask2 = pickingTask(salesOrder, "PT-2024-002");
        ReflectionTestUtils.setField(pickingTask2, "id", 2L);

        given(pickingTaskRepository.findAll()).willReturn(List.of(pickingTask1, pickingTask2));

        // when
        var result = pickingTaskService.getPickingTasks(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).taskNumber()).isEqualTo("PT-2024-001");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).taskNumber()).isEqualTo("PT-2024-002");
      }
    }
  }

  // ==================== getPickingTask ====================

  @Nested
  @DisplayName("getPickingTask 메서드는")
  class GetPickingTask {

    @Nested
    @DisplayName("존재하는 피킹 작업 ID로 조회하면")
    class WithExistingId {

      /**
       * 존재하는 피킹 작업 조회 - 정상 케이스
       *
       * <p>시나리오: 유효한 피킹 작업 ID로 단건 조회를 요청하는 상황
       *
       * <p>관점: 피킹 작업 엔티티에서 Info DTO로의 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 1인 피킹 작업이 존재함 When: getPickingTask(1L) 호출 Then: 해당 피킹 작업 정보 반환
       */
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

      /**
       * 존재하지 않는 피킹 작업 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 피킹 작업 ID로 조회를 요청하는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 피킹 작업이 존재하지 않음 When: getPickingTask(999L) 호출 Then: BusinessException 발생
       */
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

      /**
       * 피킹 작업 생성 - 정상 케이스
       *
       * <p>시나리오: 유효한 판매 주문 ID를 가진 커맨드로 피킹 작업을 생성하는 상황
       *
       * <p>관점: 피킹 작업 엔티티 생성, 저장, Info DTO 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하는 판매 주문 ID를 가진 생성 커맨드 When: createPickingTask() 호출 Then: 피킹 작업이 생성되고 정보가 반환됨
       */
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

      /**
       * 존재하지 않는 판매 주문으로 피킹 작업 생성 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 판매 주문 ID로 피킹 작업을 생성하려는 상황
       *
       * <p>관점: 외래 키 참조 무결성 위반 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 판매 주문 ID 999 When: createPickingTask() 호출 Then: BusinessException 발생
       */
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

  // ==================== assignPickingTask ====================

  @Nested
  @DisplayName("assignPickingTask 메서드는")
  class AssignPickingTask {

    @Nested
    @DisplayName("존재하는 피킹 작업에 담당자를 할당하면")
    class WithExistingPickingTask {

      /**
       * 피킹 작업 담당자 할당 - 정상 케이스
       *
       * <p>시나리오: PENDING 상태의 피킹 작업에 담당자를 할당하는 상황
       *
       * <p>관점: 피킹 작업 상태가 ASSIGNED로 변경되고 피커 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태의 피킹 작업이 존재함 When: assignPickingTask() 호출 Then: 피킹 작업 상태가
       * ASSIGNED로 변경되고 피커 정보가 기록됨
       */
      @Test
      @DisplayName("피킹 작업을 할당하고 정보를 반환한다")
      void assignsAndReturnsPickingTaskInfo() {
        // given
        Long pickingTaskId = 1L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand.builder()
                .pickerId(2L)
                .build();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);

        var picker = user("picker", "피커");
        ReflectionTestUtils.setField(picker, "id", 2L);

        given(pickingTaskRepository.findById(1L)).willReturn(Optional.of(pickingTask));
        given(userRepository.findByIdAndActiveTrue(2L)).willReturn(Optional.of(picker));

        // when
        var result = pickingTaskService.assignPickingTask(pickingTaskId, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("ASSIGNED");
        assertThat(result.pickerId()).isEqualTo(2L);
        assertThat(result.pickerName()).isEqualTo("피커");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 피킹 작업에 담당자를 할당하면")
    class WithNonExistingPickingTask {

      /**
       * 피킹 작업 담당자 할당 - 예외 케이스 (미존재 피킹 작업)
       *
       * <p>시나리오: 존재하지 않는 피킹 작업에 담당자를 할당하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 피킹 작업이 존재하지 않음 When: assignPickingTask() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long pickingTaskId = 999L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand.builder()
                .pickerId(1L)
                .build();
        ServiceContext context = adminContext();

        given(pickingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> pickingTaskService.assignPickingTask(pickingTaskId, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== startPickingTask ====================

  @Nested
  @DisplayName("startPickingTask 메서드는")
  class StartPickingTask {

    @Nested
    @DisplayName("ASSIGNED 상태의 피킹 작업을 시작하면")
    class WithAssignedPickingTask {

      /**
       * 피킹 작업 시작 - 정상 케이스
       *
       * <p>시나리오: ASSIGNED 상태의 피킹 작업을 시작하는 상황
       *
       * <p>관점: 피킹 작업 상태가 IN_PROGRESS로 변경되는지 검증
       *
       * <p>Given: ID가 1인 ASSIGNED 상태의 피킹 작업이 존재함 When: startPickingTask() 호출 Then: 피킹 작업 상태가
       * IN_PROGRESS로 변경됨
       */
      @Test
      @DisplayName("피킹 작업을 시작하고 정보를 반환한다")
      void startsAndReturnsPickingTaskInfo() {
        // given
        Long pickingTaskId = 1L;
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);

        var picker = user("picker", "피커");
        ReflectionTestUtils.setField(picker, "id", 2L);
        pickingTask.assign(picker, context.userId());

        given(pickingTaskRepository.findById(1L)).willReturn(Optional.of(pickingTask));

        // when
        var result = pickingTaskService.startPickingTask(pickingTaskId, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("IN_PROGRESS");
        assertThat(result.startedAt()).isNotNull();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 피킹 작업을 시작하면")
    class WithNonExistingPickingTask {

      /**
       * 피킹 작업 시작 - 예외 케이스 (미존재 피킹 작업)
       *
       * <p>시나리오: 존재하지 않는 피킹 작업을 시작하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 피킹 작업이 존재하지 않음 When: startPickingTask() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long pickingTaskId = 999L;
        ServiceContext context = adminContext();

        given(pickingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> pickingTaskService.startPickingTask(pickingTaskId, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== completePickingTask ====================

  @Nested
  @DisplayName("completePickingTask 메서드는")
  class CompletePickingTask {

    @Nested
    @DisplayName("IN_PROGRESS 상태의 피킹 작업을 완료하면")
    class WithInProgressPickingTask {

      /**
       * 피킹 작업 완료 - 정상 케이스
       *
       * <p>시나리오: IN_PROGRESS 상태의 피킹 작업을 완료하는 상황
       *
       * <p>관점: 피킹 작업 상태가 COMPLETED로 변경되는지 검증
       *
       * <p>Given: ID가 1인 IN_PROGRESS 상태의 피킹 작업이 존재함 When: completePickingTask() 호출 Then: 피킹 작업 상태가
       * COMPLETED로 변경됨
       */
      @Test
      @DisplayName("피킹 작업을 완료하고 정보를 반환한다")
      void completesAndReturnsPickingTaskInfo() {
        // given
        Long pickingTaskId = 1L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand.builder().build();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);

        var picker = user("picker", "피커");
        ReflectionTestUtils.setField(picker, "id", 2L);
        pickingTask.assign(picker, context.userId());
        pickingTask.start(context.userId());

        given(pickingTaskRepository.findById(1L)).willReturn(Optional.of(pickingTask));

        // when
        var result = pickingTaskService.completePickingTask(pickingTaskId, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("COMPLETED");
        assertThat(result.completedAt()).isNotNull();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 피킹 작업을 완료하면")
    class WithNonExistingPickingTask {

      /**
       * 피킹 작업 완료 - 예외 케이스 (미존재 피킹 작업)
       *
       * <p>시나리오: 존재하지 않는 피킹 작업을 완료하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 피킹 작업이 존재하지 않음 When: completePickingTask() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long pickingTaskId = 999L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand.builder().build();
        ServiceContext context = adminContext();

        given(pickingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> pickingTaskService.completePickingTask(pickingTaskId, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getPickingTaskLots ====================

  @Nested
  @DisplayName("getPickingTaskLots 메서드는")
  class GetPickingTaskLots {

    @Nested
    @DisplayName("존재하는 피킹 작업의 LOT 목록을 조회하면")
    class WithExistingPickingTask {

      /**
       * 피킹 작업 LOT 목록 조회 - 정상 케이스
       *
       * <p>시나리오: 피킹 작업에 연결된 LOT 목록을 조회하는 상황
       *
       * <p>관점: 피킹 작업에 연결된 LOT 정보가 올바르게 반환되는지 검증
       *
       * <p>Given: ID가 1인 피킹 작업이 존재함 When: getPickingTaskLots() 호출 Then: LOT 정보 반환
       */
      @Test
      @DisplayName("LOT 정보를 반환한다")
      void returnsLotInfo() {
        // given
        Long pickingTaskId = 1L;
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);

        given(pickingTaskRepository.findById(1L)).willReturn(Optional.of(pickingTask));

        // when
        var result = pickingTaskService.getPickingTaskLots(pickingTaskId, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).pickingTaskId()).isEqualTo(1L);
        assertThat(result.get(0).orderNumber()).isEqualTo("SO-2024-001");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 피킹 작업의 LOT 목록을 조회하면")
    class WithNonExistingPickingTask {

      /**
       * 피킹 작업 LOT 목록 조회 - 예외 케이스 (미존재 피킹 작업)
       *
       * <p>시나리오: 존재하지 않는 피킹 작업의 LOT 목록을 조회하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 피킹 작업이 존재하지 않음 When: getPickingTaskLots() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long pickingTaskId = 999L;
        ServiceContext context = adminContext();

        given(pickingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> pickingTaskService.getPickingTaskLots(pickingTaskId, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getMyPickingTasks ====================

  @Nested
  @DisplayName("getMyPickingTasks 메서드는")
  class GetMyPickingTasks {

    @Nested
    @DisplayName("내 피킹 작업이 없을 때")
    class WithNoData {

      /**
       * 내 피킹 작업 목록 조회 - 빈 결과
       *
       * <p>시나리오: 현재 사용자에게 할당된 피킹 작업이 없는 상황
       *
       * <p>관점: 데이터가 없을 때 빈 리스트를 반환하는지 검증
       *
       * <p>Given: 현재 사용자에게 할당된 피킹 작업이 없음 When: getMyPickingTasks() 호출 Then: 빈 리스트 반환
       */
      @Test
      @DisplayName("빈 리스트를 반환한다")
      void returnsEmptyList() {
        // given
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        given(
                pickingTaskRepository.findByPickerIdAndStatusIn(
                    context.userId(), List.of("ASSIGNED", "IN_PROGRESS")))
            .willReturn(List.of());

        // when
        var result = pickingTaskService.getMyPickingTasks(page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("내 피킹 작업이 있을 때")
    class WithData {

      /**
       * 내 피킹 작업 목록 조회 - 결과 있음
       *
       * <p>시나리오: 현재 사용자에게 할당된 피킹 작업이 존재하는 상황
       *
       * <p>관점: 현재 사용자의 피킹 작업만 올바르게 반환되는지 검증
       *
       * <p>Given: 현재 사용자에게 할당된 피킹 작업 2개가 존재함 When: getMyPickingTasks() 호출 Then: 2개의 피킹 작업 정보가 담긴
       * 리스트 반환
       */
      @Test
      @DisplayName("내 피킹 작업 목록을 반환한다")
      void returnsMyPickingTaskList() {
        // given
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);

        var picker = user("picker", "피커");
        ReflectionTestUtils.setField(picker, "id", context.userId());

        var pickingTask1 = pickingTask(salesOrder, "PT-2024-001");
        ReflectionTestUtils.setField(pickingTask1, "id", 1L);
        pickingTask1.assign(picker, context.userId());

        var pickingTask2 = pickingTask(salesOrder, "PT-2024-002");
        ReflectionTestUtils.setField(pickingTask2, "id", 2L);
        pickingTask2.assign(picker, context.userId());
        pickingTask2.start(context.userId());

        given(
                pickingTaskRepository.findByPickerIdAndStatusIn(
                    context.userId(), List.of("ASSIGNED", "IN_PROGRESS")))
            .willReturn(List.of(pickingTask1, pickingTask2));

        // when
        var result = pickingTaskService.getMyPickingTasks(page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).taskNumber()).isEqualTo("PT-2024-001");
        assertThat(result.get(0).status()).isEqualTo("ASSIGNED");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).taskNumber()).isEqualTo("PT-2024-002");
        assertThat(result.get(1).status()).isEqualTo("IN_PROGRESS");
      }
    }
  }
}
