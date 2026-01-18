package me.daejeong.andromeda.common.service.partner.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.partner.AddSupplierProductCommand;
import me.daejeong.andromeda.common.dto.partner.CreateSupplierCommand;
import me.daejeong.andromeda.common.dto.partner.SupplierHistoryInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierProductInfo;
import me.daejeong.andromeda.common.dto.partner.SupplierSearchCondition;
import me.daejeong.andromeda.common.dto.partner.UpdateSupplierCommand;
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
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SupplierInfo createSupplier(CreateSupplierCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SupplierInfo updateSupplier(
      Long id, UpdateSupplierCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteSupplier(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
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
}
