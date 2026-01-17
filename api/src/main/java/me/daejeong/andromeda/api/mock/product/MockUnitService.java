package me.daejeong.andromeda.api.mock.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.daejeong.andromeda.common.dto.product.CreateUnitCommand;
import me.daejeong.andromeda.common.dto.product.UnitInfo;
import me.daejeong.andromeda.common.dto.product.UpdateUnitCommand;
import me.daejeong.andromeda.common.service.product.UnitService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockUnitService implements UnitService {

  private final Map<String, UnitInfo> units = new ConcurrentHashMap<>();

  public MockUnitService() {
    initMockData();
  }

  private void initMockData() {
    units.put(
        "EA",
        UnitInfo.builder()
            .code("EA")
            .name("개")
            .allowDecimal(false)
            .description("기본 낱개 단위")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    units.put(
        "BOX",
        UnitInfo.builder()
            .code("BOX")
            .name("박스")
            .allowDecimal(false)
            .description("박스 단위")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    units.put(
        "KG",
        UnitInfo.builder()
            .code("KG")
            .name("킬로그램")
            .allowDecimal(true)
            .description("무게 단위")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    units.put(
        "L",
        UnitInfo.builder()
            .code("L")
            .name("리터")
            .allowDecimal(true)
            .description("부피 단위")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    units.put(
        "M",
        UnitInfo.builder()
            .code("M")
            .name("미터")
            .allowDecimal(true)
            .description("길이 단위")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<UnitInfo> getUnits(PageRequest page) {
    return new ArrayList<>(units.values());
  }

  @Override
  public UnitInfo getUnit(String unitCode) {
    return units.get(unitCode);
  }

  @Override
  public UnitInfo createUnit(CreateUnitCommand command, ServiceContext context) {
    UnitInfo unit =
        UnitInfo.builder()
            .code(command.code())
            .name(command.name())
            .allowDecimal(command.allowDecimal())
            .description(command.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    units.put(command.code(), unit);
    return unit;
  }

  @Override
  public UnitInfo updateUnit(String unitCode, UpdateUnitCommand command, ServiceContext context) {
    UnitInfo existing = units.get(unitCode);
    if (existing == null) return null;

    UnitInfo updated =
        UnitInfo.builder()
            .code(unitCode)
            .name(command.name() != null ? command.name() : existing.name())
            .allowDecimal(
                command.allowDecimal() != null ? command.allowDecimal() : existing.allowDecimal())
            .description(
                command.description() != null ? command.description() : existing.description())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    units.put(unitCode, updated);
    return updated;
  }

  @Override
  public void deleteUnit(String unitCode, ServiceContext context) {
    units.remove(unitCode);
  }

  @Override
  public List<UnitInfo> getAllUnits() {
    return new ArrayList<>(units.values());
  }
}
