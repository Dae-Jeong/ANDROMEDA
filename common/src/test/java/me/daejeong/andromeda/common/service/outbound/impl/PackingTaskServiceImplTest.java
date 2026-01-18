package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.repository.outbound.PackingTaskRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("PackingTaskServiceImpl")
@ExtendWith(MockitoExtension.class)
class PackingTaskServiceImplTest {

  @InjectMocks private PackingTaskServiceImpl packingTaskService;

  @Mock private PackingTaskRepository packingTaskRepository;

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

  @Nested
  @DisplayName("getPackingTask 메서드는")
  class GetPackingTask {

    /**
     * Given: 패킹 작업 ID와 컨텍스트가 주어짐 When: getPackingTask() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long packingTaskId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> packingTaskService.getPackingTask(packingTaskId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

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
