package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.inventory.CreateWarehouseRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateWarehouseRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.search.WarehouseSearchCriteria;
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
 * 창고 관리 API
 *
 * <p>창고 CRUD, 창고별 로케이션 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

  // private final WarehouseService warehouseService;

  /** 창고 목록 조회 */
  @GetMapping
  public ApiResponse<List<WarehouseResponse>> getWarehouses(
      @ModelAttribute WarehouseSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("WarehouseService 구현 필요");
  }

  /** 창고 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<WarehouseResponse> getWarehouse(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("WarehouseService 구현 필요");
  }

  /** 창고 생성 */
  @PostMapping
  public ApiResponse<WarehouseResponse> createWarehouse(
      @RequestBody @Valid CreateWarehouseRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("WarehouseService 구현 필요");
  }

  /** 창고 수정 (부분 수정) */
  @PatchMapping("/{id}")
  public ApiResponse<WarehouseResponse> updateWarehouse(
      @PathVariable Long id,
      @RequestBody @Valid UpdateWarehouseRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("WarehouseService 구현 필요");
  }

  /** 창고 삭제 */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteWarehouse(@PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("WarehouseService 구현 필요");
  }

  /** 창고별 로케이션 목록 */
  @GetMapping("/{id}/locations")
  public ApiResponse<List<LocationResponse>> getWarehouseLocations(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("WarehouseService 구현 필요");
  }
}
