package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.user.Department;
import me.daejeong.andromeda.common.dto.user.CreateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.UpdateDepartmentCommand;

/** 부서 테스트 픽스처 */
public class DepartmentFixture {

  // ========== Entity ==========

  /** 기본 부서 엔티티 생성 */
  public static Department department() {
    return Department.builder()
        .code("DEPT-001")
        .name("개발팀")
        .description("소프트웨어 개발 부서")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 부서 생성 */
  public static Department department(String code, String name) {
    return Department.builder()
        .code(code)
        .name(name)
        .description(name + "입니다")
        .createdBy(1L)
        .build();
  }

  /** 상위 부서가 있는 부서 생성 */
  public static Department department(String code, String name, Department parent) {
    return Department.builder()
        .code(code)
        .name(name)
        .parentDepartment(parent)
        .description(name + "입니다")
        .createdBy(1L)
        .build();
  }

  /** 영업팀 */
  public static Department salesDepartment() {
    return Department.builder()
        .code("DEPT-002")
        .name("영업팀")
        .description("영업 및 고객 관리 부서")
        .createdBy(1L)
        .build();
  }

  /** 물류팀 */
  public static Department logisticsDepartment() {
    return Department.builder()
        .code("DEPT-003")
        .name("물류팀")
        .description("창고 및 물류 관리 부서")
        .createdBy(1L)
        .build();
  }

  // ========== Command ==========

  /** 부서 생성 커맨드 */
  public static CreateDepartmentCommand createDepartmentCommand() {
    return CreateDepartmentCommand.builder()
        .code("DEPT-NEW")
        .name("신규 부서")
        .description("새로 생성된 부서입니다")
        .build();
  }

  /** 커스텀 부서 생성 커맨드 */
  public static CreateDepartmentCommand createDepartmentCommand(String code, String name) {
    return CreateDepartmentCommand.builder()
        .code(code)
        .name(name)
        .description(name + "입니다")
        .build();
  }

  /** 상위 부서 포함 부서 생성 커맨드 */
  public static CreateDepartmentCommand createDepartmentCommand(Long parentDepartmentId) {
    return CreateDepartmentCommand.builder()
        .code("DEPT-CHILD")
        .name("하위 부서")
        .parentDepartmentId(parentDepartmentId)
        .description("하위 부서입니다")
        .build();
  }

  /** 부서 수정 커맨드 */
  public static UpdateDepartmentCommand updateDepartmentCommand() {
    return UpdateDepartmentCommand.builder()
        .name("수정된 부서")
        .description("부서가 수정되었습니다")
        .active(true)
        .build();
  }

  /** 상위 부서 변경 포함 부서 수정 커맨드 */
  public static UpdateDepartmentCommand updateDepartmentCommand(Long parentDepartmentId) {
    return UpdateDepartmentCommand.builder()
        .name("수정된 부서")
        .parentDepartmentId(parentDepartmentId)
        .description("상위 부서가 변경되었습니다")
        .active(true)
        .build();
  }
}
