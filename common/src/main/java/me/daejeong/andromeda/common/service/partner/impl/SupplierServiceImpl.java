package me.daejeong.andromeda.common.service.partner.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.dto.partner.AddSupplierProductCommand;
import me.daejeong.andromeda.common.dto.partner.CreateSupplierCommand;
import me.daejeong.andromeda.common.dto.partner.SupplierHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierProductInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateSupplierCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.service.partner.SupplierService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 공급사 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierServiceImpl implements SupplierService {

  private final SupplierRepository supplierRepository;

  @Override
  public List<SupplierInfo> getSuppliers(SupplierSearchCondition condition, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public SupplierInfo getSupplier(Long id) {
    var supplier =
        supplierRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_003));

    return toInfo(supplier);
  }

  @Override
  @Transactional
  public SupplierInfo createSupplier(CreateSupplierCommand command, ServiceContext context) {
    // 코드 중복 검증
    if (supplierRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.PARTNER_004);
    }

    var supplier =
        Supplier.builder()
            .code(command.code())
            .name(command.name())
            .businessRegistrationNumber(command.businessRegistrationNumber())
            .contactName(command.contactName())
            .contactEmail(command.contactEmail())
            .contactPhone(command.contactPhone())
            .address(command.address())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = supplierRepository.save(supplier);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public SupplierInfo updateSupplier(
      Long id, UpdateSupplierCommand command, ServiceContext context) {
    var supplier =
        supplierRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_003));

    supplier.update(
        command.name(),
        command.businessRegistrationNumber(),
        command.contactName(),
        command.contactEmail(),
        command.contactPhone(),
        command.address(),
        command.notes(),
        context.userId());

    return toInfo(supplier);
  }

  @Override
  @Transactional
  public void deleteSupplier(Long id, ServiceContext context) {
    var supplier =
        supplierRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_003));

    supplier.deactivate(context.userId());
  }

  @Override
  public List<SupplierHistoryInfo> getSupplierHistory(Long id, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<SupplierProductInfo> getSupplierProducts(Long id, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SupplierProductInfo addSupplierProduct(
      Long id, AddSupplierProductCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void removeSupplierProduct(Long id, Long productId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  private SupplierInfo toInfo(Supplier supplier) {
    return SupplierInfo.builder()
        .id(supplier.getId())
        .code(supplier.getCode())
        .name(supplier.getName())
        .businessRegistrationNumber(supplier.getBusinessRegistrationNumber())
        .contactName(supplier.getContactName())
        .contactEmail(supplier.getContactEmail())
        .contactPhone(supplier.getContactPhone())
        .address(supplier.getAddress())
        .notes(supplier.getNotes())
        .active(supplier.getActive())
        .createdAt(supplier.getCreatedAt())
        .createdBy(supplier.getCreatedBy())
        .updatedAt(supplier.getUpdatedAt())
        .updatedBy(supplier.getUpdatedBy())
        .build();
  }
}
