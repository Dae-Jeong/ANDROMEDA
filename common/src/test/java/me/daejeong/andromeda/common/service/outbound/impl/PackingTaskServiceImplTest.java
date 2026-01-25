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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.PackingTask;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.fixture.OutboundShipmentFixture;
import me.daejeong.andromeda.common.repository.outbound.PackingTaskRepository;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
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

@DisplayName("PackingTaskServiceImpl")
@ExtendWith(MockitoExtension.class)
class PackingTaskServiceImplTest {

  @InjectMocks private PackingTaskServiceImpl packingTaskService;

  @Mock private PackingTaskRepository packingTaskRepository;
  @Mock private PickingTaskRepository pickingTaskRepository;
  @Mock private UserRepository userRepository;

  // ==================== getPackingTasks ====================

  @Nested
  @DisplayName("getPackingTasks 메서드는")
  class GetPackingTasks {

    @Nested
    @DisplayName("패킹 작업 데이터가 없을 때")
    class WithNoData {

      /**
       * 패킹 작업 목록 조회 - 빈 결과
       *
       * <p>시나리오: 패킹 작업 데이터가 없는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 데이터가 없을 때 빈 리스트를 반환하는지 검증
       *
       * <p>Given: 패킹 작업 데이터가 없음 When: getPackingTasks() 호출 Then: 빈 리스트 반환
       */
      @Test
      @DisplayName("빈 리스트를 반환한다")
      void returnsEmptyList() {
        // given
        PackingTaskSearchCondition condition = OutboundShipmentFixture.emptyPackingTaskCondition();
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        given(packingTaskRepository.findAll()).willReturn(List.of());

        // when
        var result = packingTaskService.getPackingTasks(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("패킹 작업 데이터가 있을 때")
    class WithData {

      /**
       * 패킹 작업 목록 조회 - 결과 있음
       *
       * <p>시나리오: 패킹 작업 데이터가 존재하는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 저장된 패킹 작업 데이터가 올바르게 Info DTO로 변환되어 반환되는지 검증
       *
       * <p>Given: 2개의 패킹 작업 데이터가 존재함 When: getPackingTasks() 호출 Then: 2개의 패킹 작업 정보가 담긴 리스트 반환
       */
      @Test
      @DisplayName("패킹 작업 목록을 반환한다")
      void returnsPackingTaskList() {
        // given
        PackingTaskSearchCondition condition = OutboundShipmentFixture.emptyPackingTaskCondition();
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);
        var packingTask1 = packingTask(pickingTask, salesOrder, "PK-2024-001");
        ReflectionTestUtils.setField(packingTask1, "id", 1L);
        var packingTask2 = packingTask(pickingTask, salesOrder, "PK-2024-002");
        ReflectionTestUtils.setField(packingTask2, "id", 2L);

        given(packingTaskRepository.findAll()).willReturn(List.of(packingTask1, packingTask2));

        // when
        var result = packingTaskService.getPackingTasks(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).taskNumber()).isEqualTo("PK-2024-001");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).taskNumber()).isEqualTo("PK-2024-002");
      }
    }
  }

  // ==================== getPackingTask ====================

  @Nested
  @DisplayName("getPackingTask 메서드는")
  class GetPackingTask {

    @Nested
    @DisplayName("존재하는 패킹 작업 ID로 조회하면")
    class WithExistingId {

      /**
       * 존재하는 패킹 작업 조회 - 정상 케이스
       *
       * <p>시나리오: 유효한 패킹 작업 ID로 단건 조회를 요청하는 상황
       *
       * <p>관점: 패킹 작업 엔티티에서 Info DTO로의 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 1인 패킹 작업이 존재함 When: getPackingTask(1L) 호출 Then: 해당 패킹 작업 정보 반환
       */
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

      /**
       * 존재하지 않는 패킹 작업 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 패킹 작업 ID로 조회를 요청하는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 패킹 작업이 존재하지 않음 When: getPackingTask(999L) 호출 Then: BusinessException 발생
       */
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

      /**
       * 패킹 작업 생성 - 정상 케이스
       *
       * <p>시나리오: 유효한 피킹 작업 ID를 가진 커맨드로 패킹 작업을 생성하는 상황
       *
       * <p>관점: 패킹 작업 엔티티 생성, 저장, Info DTO 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하는 피킹 작업 ID를 가진 생성 커맨드 When: createPackingTask() 호출 Then: 패킹 작업이 생성되고 정보가 반환됨
       */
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

      /**
       * 존재하지 않는 피킹 작업으로 패킹 작업 생성 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 피킹 작업 ID로 패킹 작업을 생성하려는 상황
       *
       * <p>관점: 외래 키 참조 무결성 위반 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 피킹 작업 ID 999 When: createPackingTask() 호출 Then: BusinessException 발생
       */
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

  // ==================== assignPackingTask ====================

  @Nested
  @DisplayName("assignPackingTask 메서드는")
  class AssignPackingTask {

    @Nested
    @DisplayName("존재하는 패킹 작업에 담당자를 할당하면")
    class WithExistingPackingTask {

      /**
       * 패킹 작업 담당자 할당 - 정상 케이스
       *
       * <p>시나리오: PENDING 상태의 패킹 작업에 담당자를 할당하는 상황
       *
       * <p>관점: 패킹 작업 상태가 ASSIGNED로 변경되고 패커 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태의 패킹 작업이 존재함 When: assignPackingTask() 호출 Then: 패킹 작업 상태가
       * ASSIGNED로 변경되고 패커 정보가 기록됨
       */
      @Test
      @DisplayName("패킹 작업을 할당하고 정보를 반환한다")
      void assignsAndReturnsPackingTaskInfo() {
        // given
        Long packingTaskId = 1L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand.builder()
                .packerId(2L)
                .build();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);
        var packingTask = packingTask(pickingTask, salesOrder);
        ReflectionTestUtils.setField(packingTask, "id", 1L);

        var packer = user("packer", "패커");
        ReflectionTestUtils.setField(packer, "id", 2L);

        given(packingTaskRepository.findById(1L)).willReturn(Optional.of(packingTask));
        given(userRepository.findByIdAndActiveTrue(2L)).willReturn(Optional.of(packer));

        // when
        var result = packingTaskService.assignPackingTask(packingTaskId, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("ASSIGNED");
        assertThat(result.packerId()).isEqualTo(2L);
        assertThat(result.packerName()).isEqualTo("패커");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 패킹 작업에 담당자를 할당하면")
    class WithNonExistingPackingTask {

      /**
       * 패킹 작업 담당자 할당 - 예외 케이스 (미존재 패킹 작업)
       *
       * <p>시나리오: 존재하지 않는 패킹 작업에 담당자를 할당하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 패킹 작업이 존재하지 않음 When: assignPackingTask() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long packingTaskId = 999L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand.builder()
                .packerId(1L)
                .build();
        ServiceContext context = adminContext();

        given(packingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> packingTaskService.assignPackingTask(packingTaskId, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== startPackingTask ====================

  @Nested
  @DisplayName("startPackingTask 메서드는")
  class StartPackingTask {

    @Nested
    @DisplayName("ASSIGNED 상태의 패킹 작업을 시작하면")
    class WithAssignedPackingTask {

      /**
       * 패킹 작업 시작 - 정상 케이스
       *
       * <p>시나리오: ASSIGNED 상태의 패킹 작업을 시작하는 상황
       *
       * <p>관점: 패킹 작업 상태가 IN_PROGRESS로 변경되는지 검증
       *
       * <p>Given: ID가 1인 ASSIGNED 상태의 패킹 작업이 존재함 When: startPackingTask() 호출 Then: 패킹 작업 상태가
       * IN_PROGRESS로 변경됨
       */
      @Test
      @DisplayName("패킹 작업을 시작하고 정보를 반환한다")
      void startsAndReturnsPackingTaskInfo() {
        // given
        Long packingTaskId = 1L;
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);
        var packingTask = packingTask(pickingTask, salesOrder);
        ReflectionTestUtils.setField(packingTask, "id", 1L);

        var packer = user("packer", "패커");
        ReflectionTestUtils.setField(packer, "id", 2L);
        packingTask.assign(packer, context.userId());

        given(packingTaskRepository.findById(1L)).willReturn(Optional.of(packingTask));

        // when
        var result = packingTaskService.startPackingTask(packingTaskId, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("IN_PROGRESS");
        assertThat(result.startedAt()).isNotNull();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 패킹 작업을 시작하면")
    class WithNonExistingPackingTask {

      /**
       * 패킹 작업 시작 - 예외 케이스 (미존재 패킹 작업)
       *
       * <p>시나리오: 존재하지 않는 패킹 작업을 시작하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 패킹 작업이 존재하지 않음 When: startPackingTask() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long packingTaskId = 999L;
        ServiceContext context = adminContext();

        given(packingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> packingTaskService.startPackingTask(packingTaskId, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== completePackingTask ====================

  @Nested
  @DisplayName("completePackingTask 메서드는")
  class CompletePackingTask {

    @Nested
    @DisplayName("IN_PROGRESS 상태의 패킹 작업을 완료하면")
    class WithInProgressPackingTask {

      /**
       * 패킹 작업 완료 - 정상 케이스
       *
       * <p>시나리오: IN_PROGRESS 상태의 패킹 작업을 완료하는 상황
       *
       * <p>관점: 패킹 작업 상태가 COMPLETED로 변경되고 포장 결과가 기록되는지 검증
       *
       * <p>Given: ID가 1인 IN_PROGRESS 상태의 패킹 작업이 존재함 When: completePackingTask() 호출 Then: 패킹 작업 상태가
       * COMPLETED로 변경되고 포장 결과가 기록됨
       */
      @Test
      @DisplayName("패킹 작업을 완료하고 정보를 반환한다")
      void completesAndReturnsPackingTaskInfo() {
        // given
        Long packingTaskId = 1L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand.builder()
                .boxCount(3)
                .totalWeight(new BigDecimal("15.5"))
                .completionNotes("정상 포장 완료")
                .build();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);
        var packingTask = packingTask(pickingTask, salesOrder);
        ReflectionTestUtils.setField(packingTask, "id", 1L);

        var packer = user("packer", "패커");
        ReflectionTestUtils.setField(packer, "id", 2L);
        packingTask.assign(packer, context.userId());
        packingTask.start(context.userId());

        given(packingTaskRepository.findById(1L)).willReturn(Optional.of(packingTask));

        // when
        var result = packingTaskService.completePackingTask(packingTaskId, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("COMPLETED");
        assertThat(result.boxCount()).isEqualTo(3);
        assertThat(result.totalWeight()).isEqualTo(new BigDecimal("15.5"));
        assertThat(result.notes()).isEqualTo("정상 포장 완료");
        assertThat(result.completedAt()).isNotNull();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 패킹 작업을 완료하면")
    class WithNonExistingPackingTask {

      /**
       * 패킹 작업 완료 - 예외 케이스 (미존재 패킹 작업)
       *
       * <p>시나리오: 존재하지 않는 패킹 작업을 완료하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 패킹 작업이 존재하지 않음 When: completePackingTask() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long packingTaskId = 999L;
        var command =
            me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand.builder().build();
        ServiceContext context = adminContext();

        given(packingTaskRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> packingTaskService.completePackingTask(packingTaskId, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getMyPackingTasks ====================

  @Nested
  @DisplayName("getMyPackingTasks 메서드는")
  class GetMyPackingTasks {

    @Nested
    @DisplayName("내 패킹 작업이 없을 때")
    class WithNoData {

      /**
       * 내 패킹 작업 목록 조회 - 빈 결과
       *
       * <p>시나리오: 현재 사용자에게 할당된 패킹 작업이 없는 상황
       *
       * <p>관점: 데이터가 없을 때 빈 리스트를 반환하는지 검증
       *
       * <p>Given: 현재 사용자에게 할당된 패킹 작업이 없음 When: getMyPackingTasks() 호출 Then: 빈 리스트 반환
       */
      @Test
      @DisplayName("빈 리스트를 반환한다")
      void returnsEmptyList() {
        // given
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        given(
                packingTaskRepository.findByPackerIdAndStatusIn(
                    context.userId(), List.of("ASSIGNED", "IN_PROGRESS")))
            .willReturn(List.of());

        // when
        var result = packingTaskService.getMyPackingTasks(page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("내 패킹 작업이 있을 때")
    class WithData {

      /**
       * 내 패킹 작업 목록 조회 - 결과 있음
       *
       * <p>시나리오: 현재 사용자에게 할당된 패킹 작업이 존재하는 상황
       *
       * <p>관점: 현재 사용자의 패킹 작업만 올바르게 반환되는지 검증
       *
       * <p>Given: 현재 사용자에게 할당된 패킹 작업 2개가 존재함 When: getMyPackingTasks() 호출 Then: 2개의 패킹 작업 정보가 담긴
       * 리스트 반환
       */
      @Test
      @DisplayName("내 패킹 작업 목록을 반환한다")
      void returnsMyPackingTaskList() {
        // given
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var pickingTask = pickingTask(salesOrder);
        ReflectionTestUtils.setField(pickingTask, "id", 1L);

        var packer = user("packer", "패커");
        ReflectionTestUtils.setField(packer, "id", context.userId());

        var packingTask1 = packingTask(pickingTask, salesOrder, "PK-2024-001");
        ReflectionTestUtils.setField(packingTask1, "id", 1L);
        packingTask1.assign(packer, context.userId());

        var packingTask2 = packingTask(pickingTask, salesOrder, "PK-2024-002");
        ReflectionTestUtils.setField(packingTask2, "id", 2L);
        packingTask2.assign(packer, context.userId());
        packingTask2.start(context.userId());

        given(
                packingTaskRepository.findByPackerIdAndStatusIn(
                    context.userId(), List.of("ASSIGNED", "IN_PROGRESS")))
            .willReturn(List.of(packingTask1, packingTask2));

        // when
        var result = packingTaskService.getMyPackingTasks(page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).taskNumber()).isEqualTo("PK-2024-001");
        assertThat(result.get(0).status()).isEqualTo("ASSIGNED");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).taskNumber()).isEqualTo("PK-2024-002");
        assertThat(result.get(1).status()).isEqualTo("IN_PROGRESS");
      }
    }
  }
}
