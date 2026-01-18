package me.daejeong.andromeda.common.service.product.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CreateUnitCommand;
import me.daejeong.andromeda.common.dto.product.UnitInfo;
import me.daejeong.andromeda.common.dto.product.UpdateUnitCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import me.daejeong.andromeda.common.service.product.UnitService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 단위 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UnitServiceImpl implements UnitService {

  private final UnitRepository unitRepository;

  @Override
  public List<UnitInfo> getUnits(PageRequest page) {
    // TODO: 페이징 처리
    return unitRepository.findAll().stream().map(this::toInfo).toList();
  }

  @Override
  public UnitInfo getUnit(String unitCode) {
    var unit =
        unitRepository
            .findById(unitCode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));
    return toInfo(unit);
  }

  @Override
  @Transactional
  public UnitInfo createUnit(CreateUnitCommand command, ServiceContext context) {
    // 코드 중복 검증
    if (unitRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.COMMON_005);
    }

    var unit =
        Unit.builder()
            .code(command.code())
            .name(command.name())
            .allowDecimal(command.allowDecimal())
            .description(command.description())
            .createdBy(context.userId())
            .build();

    var saved = unitRepository.save(unit);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public UnitInfo updateUnit(String unitCode, UpdateUnitCommand command, ServiceContext context) {
    var unit =
        unitRepository
            .findById(unitCode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    unit.update(command.name(), command.allowDecimal(), command.description(), context.userId());

    return toInfo(unit);
  }

  @Override
  @Transactional
  public void deleteUnit(String unitCode, ServiceContext context) {
    var unit =
        unitRepository
            .findById(unitCode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));
    unit.deactivate(context.userId());
  }

  @Override
  public List<UnitInfo> getAllUnits() {
    return unitRepository.findAll().stream().map(this::toInfo).toList();
  }

  private UnitInfo toInfo(Unit unit) {
    return UnitInfo.builder()
        .code(unit.getCode())
        .name(unit.getName())
        .allowDecimal(unit.getAllowDecimal())
        .description(unit.getDescription())
        .active(unit.getActive())
        .createdAt(unit.getCreatedAt())
        .createdBy(unit.getCreatedBy())
        .updatedAt(unit.getUpdatedAt())
        .updatedBy(unit.getUpdatedBy())
        .build();
  }
}
