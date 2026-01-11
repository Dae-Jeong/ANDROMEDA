package me.daejeong.andromeda.api.docs.user;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 권한 관리 API 문서 */
public final class PermissionDocs {

  private PermissionDocs() {}

  /** GET /api/v1/permissions - 전체 권한 목록 조회 */
  public static class GetPermissions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "전체 권한 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리 > 권한 설정**

          ## 기능
          시스템에 정의된 전체 권한 목록을 도메인별로 그룹화하여 조회합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "domain": "USER",
                "domainName": "사용자 관리",
                "permissions": [
                  {
                    "id": 1,
                    "code": "USER_READ",
                    "name": "사용자 조회",
                    "description": "사용자 목록 및 상세 정보 조회"
                  },
                  {
                    "id": 2,
                    "code": "USER_CREATE",
                    "name": "사용자 생성",
                    "description": "신규 사용자 등록"
                  },
                  {
                    "id": 3,
                    "code": "USER_UPDATE",
                    "name": "사용자 수정",
                    "description": "사용자 정보 수정"
                  },
                  {
                    "id": 4,
                    "code": "USER_DELETE",
                    "name": "사용자 삭제",
                    "description": "사용자 삭제"
                  }
                ]
              },
              {
                "domain": "INVENTORY",
                "domainName": "재고 관리",
                "permissions": [
                  {
                    "id": 10,
                    "code": "INVENTORY_READ",
                    "name": "재고 조회",
                    "description": "재고 현황 조회"
                  }
                ]
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - 권한은 시스템에서 미리 정의됨 (동적 생성 불가)
          - 도메인별로 그룹화하여 역할 설정 UI에서 활용
          - 권한 코드는 {DOMAIN}_{ACTION} 형식
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
