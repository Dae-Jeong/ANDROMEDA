package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("PickingTaskServiceImpl")
@ExtendWith(MockitoExtension.class)
class PickingTaskServiceImplTest {

  @InjectMocks private PickingTaskServiceImpl pickingTaskService;

  @Mock private PickingTaskRepository pickingTaskRepository;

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

  @Nested
  @DisplayName("getPickingTask 메서드는")
  class GetPickingTask {

    /**
     * Given: 피킹 작업 ID와 컨텍스트가 주어짐 When: getPickingTask() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long pickingTaskId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> pickingTaskService.getPickingTask(pickingTaskId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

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
