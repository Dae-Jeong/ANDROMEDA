package me.daejeong.andromeda.api.controller.product;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.product.UnitDocs;
import me.daejeong.andromeda.api.dto.request.product.CreateUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.UnitResponse;
import me.daejeong.andromeda.api.mapper.product.ProductMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.product.UnitService;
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
 * 단위 관리 API
 *
 * <p>측정 단위 CRUD 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/units")
@RequiredArgsConstructor
@Tag(name = "단위", description = "측정 단위 CRUD")
public class UnitController {

  private final UnitService unitService;
  private final ProductMapper productMapper;

  @ApiDocs(UnitDocs.GetUnits.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<UnitResponse>>> getUnits(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    var pageRequest = productMapper.toPageRequest(page);
    var result = unitService.getUnits(pageRequest);
    return ApiResponse.ok(productMapper.toUnitResponseList(result));
  }

  @ApiDocs(UnitDocs.GetUnit.class)
  @GetMapping("/{unitCode}")
  public ResponseEntity<ApiBody<UnitResponse>> getUnit(
      @PathVariable String unitCode, @Context RequestContext context) {
    var result = unitService.getUnit(unitCode);
    return ApiResponse.ok(productMapper.toResponse(result));
  }

  @ApiDocs(UnitDocs.CreateUnit.class)
  @PostMapping
  public ResponseEntity<ApiBody<UnitResponse>> createUnit(
      @RequestBody @Valid CreateUnitRequest request, @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = unitService.createUnit(command, serviceContext);
    return ApiResponse.created(productMapper.toResponse(result));
  }

  @ApiDocs(UnitDocs.UpdateUnit.class)
  @PatchMapping("/{unitCode}")
  public ResponseEntity<ApiBody<UnitResponse>> updateUnit(
      @PathVariable String unitCode,
      @RequestBody @Valid UpdateUnitRequest request,
      @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = unitService.updateUnit(unitCode, command, serviceContext);
    return ApiResponse.ok(productMapper.toResponse(result));
  }

  @ApiDocs(UnitDocs.DeleteUnit.class)
  @DeleteMapping("/{unitCode}")
  public ResponseEntity<Void> deleteUnit(
      @PathVariable String unitCode, @Context RequestContext context) {
    var serviceContext = productMapper.toServiceContext(context);
    unitService.deleteUnit(unitCode, serviceContext);
    return ApiResponse.noContent();
  }
}
