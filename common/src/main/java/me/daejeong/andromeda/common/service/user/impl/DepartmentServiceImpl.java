package me.daejeong.andromeda.common.service.user.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.user.Department;
import me.daejeong.andromeda.common.dto.user.CreateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.DepartmentSearchCondition;
import me.daejeong.andromeda.common.dto.user.UpdateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.user.DepartmentRepository;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import me.daejeong.andromeda.common.service.user.DepartmentService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 부서 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

  private final DepartmentRepository departmentRepository;
  private final UserRepository userRepository;

  @Override
  public List<DepartmentInfo> getDepartments(
      DepartmentSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public DepartmentInfo getDepartment(Long id, ServiceContext context) {
    var department =
        departmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_009));

    return toInfo(department);
  }

  @Override
  @Transactional
  public DepartmentInfo createDepartment(CreateDepartmentCommand command, ServiceContext context) {
    // 부서 코드 중복 검증
    if (departmentRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.USER_010);
    }

    // 상위 부서 조회
    Department parentDepartment = null;
    if (command.parentDepartmentId() != null) {
      parentDepartment =
          departmentRepository
              .findById(command.parentDepartmentId())
              .orElseThrow(() -> new BusinessException(ErrorCode.USER_009));
    }

    var department =
        Department.builder()
            .code(command.code())
            .name(command.name())
            .parentDepartment(parentDepartment)
            .description(command.description())
            .createdBy(context.userId())
            .build();

    var saved = departmentRepository.save(department);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public DepartmentInfo updateDepartment(
      Long id, UpdateDepartmentCommand command, ServiceContext context) {
    var department =
        departmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_009));

    // 상위 부서 조회
    Department parentDepartment = null;
    if (command.parentDepartmentId() != null) {
      parentDepartment =
          departmentRepository
              .findById(command.parentDepartmentId())
              .orElseThrow(() -> new BusinessException(ErrorCode.USER_009));
    }

    department.update(command.name(), parentDepartment, command.description(), context.userId());

    return toInfo(department);
  }

  @Override
  @Transactional
  public void deleteDepartment(Long id, ServiceContext context) {
    var department =
        departmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_009));

    // 하위 부서 존재 여부 확인
    if (departmentRepository.existsByParentDepartmentId(id)) {
      throw new BusinessException(ErrorCode.USER_011);
    }

    // 소속 사용자 존재 여부 확인
    if (userRepository.existsByDepartmentId(id)) {
      throw new BusinessException(ErrorCode.USER_012);
    }

    department.deactivate(context.userId());
  }

  @Override
  public List<DepartmentInfo> getChildDepartments(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<UserInfo> getDepartmentUsers(Long id, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<DepartmentInfo> getDepartmentTree(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  private DepartmentInfo toInfo(Department department) {
    return DepartmentInfo.builder()
        .id(department.getId())
        .code(department.getCode())
        .name(department.getName())
        .parentDepartmentId(
            department.getParentDepartment() != null
                ? department.getParentDepartment().getId()
                : null)
        .parentDepartmentName(
            department.getParentDepartment() != null
                ? department.getParentDepartment().getName()
                : null)
        .description(department.getDescription())
        .active(department.getActive())
        .createdAt(department.getCreatedAt())
        .createdBy(department.getCreatedBy())
        .updatedAt(department.getUpdatedAt())
        .updatedBy(department.getUpdatedBy())
        .build();
  }
}
