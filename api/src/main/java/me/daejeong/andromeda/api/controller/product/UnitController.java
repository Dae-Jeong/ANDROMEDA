package me.daejeong.andromeda.api.controller.product;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.product.CreateUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.UnitResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 단위 관리 API
 *
 * <p>측정 단위 CRUD 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/units")
@RequiredArgsConstructor
public class UnitController {

  // private final UnitService unitService;

  /** 단위 목록 조회 */
  @GetMapping
  public ApiResponse<List<UnitResponse>> getUnits(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    throw new UnsupportedOperationException("UnitService 구현 필요");
  }

  /** 단위 상세 조회 */
  @GetMapping("/{unitCode}")
  public ApiResponse<UnitResponse> getUnit(
      @PathVariable String unitCode, @Context RequestContext context) {
    throw new UnsupportedOperationException("UnitService 구현 필요");
  }

  /** 단위 생성 */
  @PostMapping
  public ApiResponse<UnitResponse> createUnit(
      @RequestBody @Valid CreateUnitRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("UnitService 구현 필요");
  }

  /** 단위 수정 (부분 수정) */
  @PatchMapping("/{unitCode}")
  public ApiResponse<UnitResponse> updateUnit(
      @PathVariable String unitCode,
      @RequestBody @Valid UpdateUnitRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("UnitService 구현 필요");
  }

  /** 단위 삭제 */
  @DeleteMapping("/{unitCode}")
  public ApiResponse<Void> deleteUnit(
      @PathVariable String unitCode, @Context RequestContext context) {
    throw new UnsupportedOperationException("UnitService 구현 필요");
  }
}
