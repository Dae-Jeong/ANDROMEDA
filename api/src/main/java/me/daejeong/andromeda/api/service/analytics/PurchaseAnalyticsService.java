package me.daejeong.andromeda.api.service.analytics;

import java.time.LocalDate;
import me.daejeong.andromeda.api.dto.response.analytics.LeadTimeAnalysisResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseBySupplierResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseSummaryResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 구매 분석 서비스 */
public interface PurchaseAnalyticsService {

  /** 구매 요약 조회 */
  PurchaseSummaryResponse getPurchaseSummary(
      LocalDate startDate, LocalDate endDate, RequestContext context);

  /** 공급업체별 구매 조회 */
  PurchaseBySupplierResponse getPurchaseBySupplier(
      LocalDate startDate, LocalDate endDate, RequestContext context);

  /** 리드타임 분석 */
  LeadTimeAnalysisResponse getLeadTimeAnalysis(
      LocalDate startDate, LocalDate endDate, RequestContext context);
}
