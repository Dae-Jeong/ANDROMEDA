package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inventory.WarehouseDocs;
import me.daejeong.andromeda.api.dto.request.inventory.CreateWarehouseRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateWarehouseRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.search.WarehouseSearchCriteria;
import me.daejeong.andromeda.api.mapper.inventory.InventoryMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.inventory.WarehouseService;
import org.springframework.http.ResponseEntity;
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

  private final WarehouseService warehouseService;
  private final InventoryMapper inventoryMapper;

  /** 창고 목록 조회 */
  @ApiDocs(WarehouseDocs.GetWarehouses.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<WarehouseResponse>>> getWarehouses(
      @ModelAttribute WarehouseSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = inventoryMapper.toCondition(criteria);
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = warehouseService.getWarehouses(condition, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toWarehouseResponseList(result));
  }

  /** 창고 상세 조회 */
  @ApiDocs(WarehouseDocs.GetWarehouse.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<WarehouseResponse>> getWarehouse(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = warehouseService.getWarehouse(id, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 창고 생성 */
  @ApiDocs(WarehouseDocs.CreateWarehouse.class)
  @PostMapping
  public ResponseEntity<ApiBody<WarehouseResponse>> createWarehouse(
      @RequestBody @Valid CreateWarehouseRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = warehouseService.createWarehouse(command, serviceContext);
    return ApiResponse.created(inventoryMapper.toResponse(result));
  }

  /** 창고 수정 (부분 수정) */
  @ApiDocs(WarehouseDocs.UpdateWarehouse.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<WarehouseResponse>> updateWarehouse(
      @PathVariable Long id,
      @RequestBody @Valid UpdateWarehouseRequest request,
      @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = warehouseService.updateWarehouse(id, command, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 창고 삭제 */
  @ApiDocs(WarehouseDocs.DeleteWarehouse.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteWarehouse(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    warehouseService.deleteWarehouse(id, serviceContext);
    return ApiResponse.noContent();
  }

  /** 창고별 로케이션 목록 */
  @ApiDocs(WarehouseDocs.GetWarehouseLocations.class)
  @GetMapping("/{id}/locations")
  public ResponseEntity<ApiBody<List<LocationResponse>>> getWarehouseLocations(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = warehouseService.getWarehouseLocations(id, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toLocationResponseList(result));
  }
}
