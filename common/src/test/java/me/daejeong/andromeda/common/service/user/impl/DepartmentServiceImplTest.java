package me.daejeong.andromeda.common.service.user.impl;

import static me.daejeong.andromeda.common.fixture.DepartmentFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.user.Department;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.user.DepartmentRepository;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("DepartmentServiceImpl")
@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTest {

  @InjectMocks private DepartmentServiceImpl departmentService;

  @Mock private DepartmentRepository departmentRepository;
  @Mock private UserRepository userRepository;

  // ==================== getDepartment ====================

  @Nested
  @DisplayName("getDepartment 메서드는")
  class GetDepartment {

    @Nested
    @DisplayName("존재하는 부서 ID로 조회하면")
    class WithExistingId {

      /**
       * 부서 단건 조회 - 정상 케이스
       *
       * <p>시나리오: 존재하는 부서 ID로 조회 시 부서 정보를 정상적으로 반환한다.
       *
       * <p>관점: 부서 조회 기본 동작 검증
       *
       * <p>Given: ID가 1인 부서가 존재함 When: getDepartment(1L) 호출 Then: 해당 부서 정보 반환
       */
      @Test
      @DisplayName("부서 정보를 반환한다")
      void returnsDepartmentInfo() {
        // given
        var dept = department();
        ReflectionTestUtils.setField(dept, "id", 1L);
        given(departmentRepository.findById(1L)).willReturn(Optional.of(dept));

        // when
        var result = departmentService.getDepartment(1L, adminContext());

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("DEPT-001");
        assertThat(result.name()).isEqualTo("개발팀");
        assertThat(result.description()).isEqualTo("소프트웨어 개발 부서");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 부서 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 부서 단건 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 부서 ID로 조회 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 조회 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 부서가 존재하지 않음 When: getDepartment(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(departmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> departmentService.getDepartment(999L, adminContext()))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createDepartment ====================

  @Nested
  @DisplayName("createDepartment 메서드는")
  class CreateDepartment {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 부서 생성 - 정상 케이스
       *
       * <p>시나리오: 유효한 부서 정보로 생성 요청 시 부서가 생성되고 정보가 반환된다.
       *
       * <p>관점: 부서 생성 기본 동작 및 엔티티 저장 검증
       *
       * <p>Given: 중복되지 않는 부서 코드를 가진 생성 커맨드 When: createDepartment() 호출 Then: 부서가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("부서를 생성하고 정보를 반환한다")
      void createsAndReturnsDepartmentInfo() {
        // given
        var command = createDepartmentCommand();
        var context = adminContext();

        given(departmentRepository.existsByCode(command.code())).willReturn(false);
        given(departmentRepository.save(any(Department.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Department.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = departmentService.createDepartment(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.description()).isEqualTo(command.description());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Department.class);
        then(departmentRepository).should().save(captor.capture());
        var savedDept = captor.getValue();
        assertThat(savedDept.getCode()).isEqualTo(command.code());
        assertThat(savedDept.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 부서 코드로 호출하면")
    class WithDuplicateCode {

      /**
       * 부서 생성 - 코드 중복 예외 케이스
       *
       * <p>시나리오: 이미 존재하는 부서 코드로 생성 요청 시 예외가 발생한다.
       *
       * <p>관점: 부서 코드 유일성 제약 조건 검증
       *
       * <p>Given: 이미 존재하는 부서 코드 "DEPT-NEW" When: createDepartment() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createDepartmentCommand();
        var context = adminContext();

        given(departmentRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> departmentService.createDepartment(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("상위 부서를 지정하여 호출하면")
    class WithParentDepartment {

      /**
       * 부서 생성 - 상위 부서 지정 케이스
       *
       * <p>시나리오: 상위 부서를 지정하여 하위 부서를 생성하면 계층 구조가 설정된다.
       *
       * <p>관점: 부서 계층 구조(트리) 생성 기능 검증
       *
       * <p>Given: 상위 부서 ID가 지정된 생성 커맨드 When: createDepartment() 호출 Then: 상위 부서가 설정된 부서가 생성됨
       */
      @Test
      @DisplayName("상위 부서가 설정된 부서를 생성한다")
      void createsWithParentDepartment() {
        // given
        var parentDept = department();
        ReflectionTestUtils.setField(parentDept, "id", 1L);
        var command = createDepartmentCommand(1L);
        var context = adminContext();

        given(departmentRepository.existsByCode(command.code())).willReturn(false);
        given(departmentRepository.findById(1L)).willReturn(Optional.of(parentDept));
        given(departmentRepository.save(any(Department.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Department.class);
                  ReflectionTestUtils.setField(saved, "id", 2L);
                  return saved;
                });

        // when
        var result = departmentService.createDepartment(command, context);

        // then
        assertThat(result.id()).isEqualTo(2L);
        assertThat(result.parentDepartmentId()).isEqualTo(1L);
      }
    }
  }

  // ==================== updateDepartment ====================

  @Nested
  @DisplayName("updateDepartment 메서드는")
  class UpdateDepartment {

    @Nested
    @DisplayName("존재하는 부서를 수정하면")
    class WithExistingDepartment {

      /**
       * 부서 수정 - 정상 케이스
       *
       * <p>시나리오: 존재하는 부서 정보를 수정하면 변경된 정보가 반환된다.
       *
       * <p>관점: 부서 수정 기본 동작 검증
       *
       * <p>Given: ID가 1인 부서가 존재함 When: updateDepartment() 호출 Then: 부서 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 부서 정보를 반환한다")
      void updatesAndReturnsDepartmentInfo() {
        // given
        var dept = department();
        ReflectionTestUtils.setField(dept, "id", 1L);
        var command = updateDepartmentCommand();
        var context = adminContext();

        given(departmentRepository.findById(1L)).willReturn(Optional.of(dept));

        // when
        var result = departmentService.updateDepartment(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.description()).isEqualTo(command.description());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 부서를 수정하면")
    class WithNonExistingDepartment {

      /**
       * 부서 수정 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 부서를 수정하려고 하면 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 수정 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 부서가 존재하지 않음 When: updateDepartment() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateDepartmentCommand();
        var context = adminContext();

        given(departmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> departmentService.updateDepartment(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteDepartment ====================

  @Nested
  @DisplayName("deleteDepartment 메서드는")
  class DeleteDepartment {

    @Nested
    @DisplayName("존재하는 부서를 삭제하면")
    class WithExistingDepartment {

      /**
       * 부서 삭제 - 정상 케이스 (Soft Delete)
       *
       * <p>시나리오: 존재하는 부서를 삭제하면 비활성화(soft delete) 처리된다.
       *
       * <p>관점: 부서 삭제 시 물리적 삭제가 아닌 비활성화 처리 검증
       *
       * <p>Given: ID가 1인 부서가 존재하고 하위 부서 및 소속 사용자가 없음 When: deleteDepartment() 호출 Then: 부서가 비활성화됨
       * (soft delete)
       */
      @Test
      @DisplayName("부서를 비활성화한다")
      void deactivatesDepartment() {
        // given
        var dept = department();
        ReflectionTestUtils.setField(dept, "id", 1L);
        var context = adminContext();

        given(departmentRepository.findById(1L)).willReturn(Optional.of(dept));
        given(departmentRepository.existsByParentDepartmentId(1L)).willReturn(false);
        given(userRepository.existsByDepartmentId(1L)).willReturn(false);

        // when
        departmentService.deleteDepartment(1L, context);

        // then
        assertThat(dept.getActive()).isFalse();
        assertThat(dept.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 부서를 삭제하면")
    class WithNonExistingDepartment {

      /**
       * 부서 삭제 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 부서를 삭제하려고 하면 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 부서가 존재하지 않음 When: deleteDepartment() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(departmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> departmentService.deleteDepartment(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("하위 부서가 있는 부서를 삭제하면")
    class WithChildDepartments {

      /**
       * 부서 삭제 - 하위 부서 존재 예외 케이스
       *
       * <p>시나리오: 하위 부서가 있는 부서를 삭제하려고 하면 예외가 발생한다.
       *
       * <p>관점: 계층 구조 무결성 보장을 위한 삭제 제한 검증
       *
       * <p>Given: ID가 1인 부서에 하위 부서가 존재함 When: deleteDepartment() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var dept = department();
        ReflectionTestUtils.setField(dept, "id", 1L);
        var context = adminContext();

        given(departmentRepository.findById(1L)).willReturn(Optional.of(dept));
        given(departmentRepository.existsByParentDepartmentId(1L)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> departmentService.deleteDepartment(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("소속 사용자가 있는 부서를 삭제하면")
    class WithDepartmentUsers {

      /**
       * 부서 삭제 - 소속 사용자 존재 예외 케이스
       *
       * <p>시나리오: 소속 사용자가 있는 부서를 삭제하려고 하면 예외가 발생한다.
       *
       * <p>관점: 참조 무결성 보장을 위한 삭제 제한 검증 (FK 제약)
       *
       * <p>Given: ID가 1인 부서에 소속 사용자가 존재함 When: deleteDepartment() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var dept = department();
        ReflectionTestUtils.setField(dept, "id", 1L);
        var context = adminContext();

        given(departmentRepository.findById(1L)).willReturn(Optional.of(dept));
        given(departmentRepository.existsByParentDepartmentId(1L)).willReturn(false);
        given(userRepository.existsByDepartmentId(1L)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> departmentService.deleteDepartment(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
