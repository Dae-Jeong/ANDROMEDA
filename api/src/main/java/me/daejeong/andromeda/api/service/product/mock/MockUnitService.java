package me.daejeong.andromeda.api.service.product.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.daejeong.andromeda.api.dto.request.product.CreateUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.UnitResponse;
import me.daejeong.andromeda.api.service.product.UnitService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockUnitService implements UnitService {

  private final Map<String, UnitResponse> units = new ConcurrentHashMap<>();

  public MockUnitService() {
    initMockData();
  }

  private void initMockData() {
    units.put(
        "EA",
        UnitResponse.builder()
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
        UnitResponse.builder()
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
        UnitResponse.builder()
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
        UnitResponse.builder()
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
        UnitResponse.builder()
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
  public List<UnitResponse> getUnits(CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(units.values());
  }

  @Override
  public UnitResponse getUnit(String unitCode, RequestContext context) {
    return units.get(unitCode);
  }

  @Override
  public UnitResponse createUnit(CreateUnitRequest request, RequestContext context) {
    UnitResponse unit =
        UnitResponse.builder()
            .code(request.code())
            .name(request.name())
            .allowDecimal(request.allowDecimal())
            .description(request.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    units.put(request.code(), unit);
    return unit;
  }

  @Override
  public UnitResponse updateUnit(
      String unitCode, UpdateUnitRequest request, RequestContext context) {
    UnitResponse existing = units.get(unitCode);
    if (existing == null) return null;

    UnitResponse updated =
        UnitResponse.builder()
            .code(unitCode)
            .name(request.name() != null ? request.name() : existing.name())
            .allowDecimal(
                request.allowDecimal() != null ? request.allowDecimal() : existing.allowDecimal())
            .description(
                request.description() != null ? request.description() : existing.description())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    units.put(unitCode, updated);
    return updated;
  }

  @Override
  public void deleteUnit(String unitCode, RequestContext context) {
    units.remove(unitCode);
  }

  @Override
  public List<UnitResponse> getAllUnits(RequestContext context) {
    return new ArrayList<>(units.values());
  }
}
