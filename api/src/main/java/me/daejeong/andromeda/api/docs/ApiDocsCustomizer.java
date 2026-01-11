package me.daejeong.andromeda.api.docs;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

/**
 * @ApiDocs 어노테이션을 처리하여 Swagger 문서에 반영하는 커스터마이저.
 *
 * <p>Controller 메서드에 @ApiDocs가 붙어있으면, 지정된 ApiDocsProvider에서 문서 정보를 읽어와 Operation 객체에 설정합니다.
 */
@Component
public class ApiDocsCustomizer implements OperationCustomizer {

  @Override
  public Operation customize(Operation operation, HandlerMethod handlerMethod) {
    ApiDocs apiDocs = handlerMethod.getMethodAnnotation(ApiDocs.class);

    if (apiDocs == null) {
      return operation;
    }

    try {
      // ApiDocsProvider 인스턴스 생성
      ApiDocsProvider provider = apiDocs.value().getDeclaredConstructor().newInstance();

      // Summary 설정
      String summary = provider.summary();
      if (summary != null && !summary.isBlank()) {
        operation.setSummary(summary);
      }

      // Description 설정
      String description = provider.description();
      if (description != null && !description.isBlank()) {
        operation.setDescription(description);
      }

      // Responses 설정 (기존 응답에 추가)
      ApiResponses responses = provider.responses();
      if (responses != null) {
        if (operation.getResponses() == null) {
          operation.setResponses(responses);
        } else {
          responses.forEach(
              (code, response) -> operation.getResponses().addApiResponse(code, response));
        }
      }

      // Deprecated 설정
      if (provider.deprecated()) {
        operation.setDeprecated(true);
      }

    } catch (Exception e) {
      // Provider 생성 실패 시 로그만 남기고 기본 동작 유지
      // 실제 운영에서는 로깅 프레임워크 사용 권장
      System.err.println(
          "Failed to create ApiDocsProvider: "
              + apiDocs.value().getName()
              + " - "
              + e.getMessage());
    }

    return operation;
  }
}
