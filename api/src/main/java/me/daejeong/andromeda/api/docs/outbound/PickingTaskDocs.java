package me.daejeong.andromeda.api.docs.outbound;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 피킹 작업 관리 API 문서 */
public final class PickingTaskDocs {

  private PickingTaskDocs() {}

  /** GET /api/v1/picking-tasks - 피킹 작업 목록 조회 */
  public static class GetPickingTasks implements ApiDocsProvider {

    @Override
    public String summary() {
      return "피킹 작업 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 피킹 관리** - 피킹 작업 목록 테이블

          ## 기능
          검색 조건에 맞는 피킹 작업 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `status` | string | X | 작업 상태 (PENDING, ASSIGNED, IN_PROGRESS, COMPLETED) |
          | `assigneeId` | long | X | 담당자 ID로 필터링 |
          | `salesOrderId` | long | X | 주문 ID로 필터링 |
          | `createdDateFrom` | date | X | 생성일 시작 |
          | `createdDateTo` | date | X | 생성일 종료 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "taskNumber": "PK-20240115-001",
                "salesOrderId": 10,
                "salesOrderNumber": "SO-20240115-001",
                "status": "PENDING",
                "assigneeId": null,
                "assigneeName": null,
                "totalItems": 5,
                "completedItems": 0,
                "priority": "NORMAL",
                "createdAt": "2024-01-15T10:30:00"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 상태 설명
          - `PENDING`: 대기 중 (피커 미할당)
          - `ASSIGNED`: 할당됨 (피커 할당 완료)
          - `IN_PROGRESS`: 진행 중 (피킹 작업 중)
          - `COMPLETED`: 완료

          ## 정렬
          - `priority` ASC, `createdAt` ASC (우선순위 높은 것, 오래된 것 먼저)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/picking-tasks/{id} - 피킹 작업 상세 조회 */
  public static class GetPickingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "피킹 작업 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 피킹 관리 > 상세**

          ## 기능
          특정 피킹 작업의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 피킹 작업 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PK-20240115-001",
              "salesOrderId": 10,
              "salesOrderNumber": "SO-20240115-001",
              "status": "IN_PROGRESS",
              "assigneeId": 5,
              "assigneeName": "홍길동",
              "totalItems": 5,
              "completedItems": 3,
              "priority": "HIGH",
              "startedAt": "2024-01-15T11:00:00",
              "completedAt": null,
              "memo": "3층 창고 우선",
              "createdAt": "2024-01-15T10:30:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("피킹 작업", "PICKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/picking-tasks - 피킹 작업 생성 */
  public static class CreatePickingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "피킹 작업 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 피킹 관리 > 신규 생성**

          ## 기능
          새로운 피킹 작업을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `salesOrderId` | long | O | 판매 주문 ID |
          | `priority` | string | X | 우선순위 (LOW, NORMAL, HIGH, URGENT) |
          | `memo` | string | X | 메모 |

          ## 요청 예시
          ```json
          {
            "salesOrderId": 10,
            "priority": "HIGH",
            "memo": "긴급 출고 요청"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PK-20240115-001",
              "salesOrderId": 10,
              "salesOrderNumber": "SO-20240115-001",
              "status": "PENDING",
              "priority": "HIGH",
              "createdAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 주문이 CONFIRMED 상태여야 생성 가능
          - 작업번호는 자동 생성됨 (PK-YYYYMMDD-NNN)
          - 초기 상태는 PENDING
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/picking-tasks/{id}/assign - 피커 할당 */
  public static class AssignPickingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "피커 할당";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 피킹 관리 > 할당**

          ## 기능
          피킹 작업에 담당자(피커)를 할당합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 피킹 작업 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `assigneeId` | long | O | 담당자(피커) ID |

          ## 요청 예시
          ```json
          {
            "assigneeId": 5
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PK-20240115-001",
              "status": "ASSIGNED",
              "assigneeId": 5,
              "assigneeName": "홍길동",
              "assignedAt": "2024-01-15T10:45:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 할당 가능
          - 할당 시 상태가 ASSIGNED로 변경됨
          - 이미 할당된 경우 재할당 가능
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("피킹 작업", "PICKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/picking-tasks/{id}/start - 피킹 시작 */
  public static class StartPickingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "피킹 시작";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 피킹 관리 > 시작** (또는 모바일 PDA)

          ## 기능
          피킹 작업을 시작합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 피킹 작업 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PK-20240115-001",
              "status": "IN_PROGRESS",
              "startedAt": "2024-01-15T11:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - ASSIGNED 상태에서만 시작 가능
          - 할당된 담당자만 시작 가능 (본인 확인)
          - 시작 시 상태가 IN_PROGRESS로 변경됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("피킹 작업", "PICKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/picking-tasks/{id}/complete - 피킹 완료 */
  public static class CompletePickingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "피킹 완료";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 피킹 관리 > 완료** (또는 모바일 PDA)

          ## 기능
          피킹 작업을 완료 처리합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 피킹 작업 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `memo` | string | X | 완료 메모 |
          | `pickedItems` | array | X | 실제 피킹된 품목 목록 (미입력 시 전체 완료) |
          | `pickedItems[].lotId` | long | O | LOT ID |
          | `pickedItems[].quantity` | int | O | 피킹 수량 |

          ## 요청 예시
          ```json
          {
            "memo": "피킹 완료"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PK-20240115-001",
              "status": "COMPLETED",
              "completedAt": "2024-01-15T12:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - IN_PROGRESS 상태에서만 완료 가능
          - 모든 품목이 피킹되어야 완료 가능
          - 완료 시 패킹 작업 자동 생성 가능 (설정에 따라)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("피킹 작업", "PICKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/picking-tasks/{id}/lots - 피킹 작업별 LOT 목록 조회 */
  public static class GetPickingTaskLots implements ApiDocsProvider {

    @Override
    public String summary() {
      return "피킹 작업별 LOT 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 피킹 관리 > 상세 > LOT 목록** (또는 모바일 PDA)

          ## 기능
          피킹 작업에서 수집해야 할 LOT 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 피킹 작업 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "pickingTaskId": 1,
                "productId": 100,
                "productCode": "PRD-001",
                "productName": "상품A",
                "lotId": 50,
                "lotNumber": "LOT-20240101-001",
                "quantity": 5,
                "locationCode": "A-01-01",
                "zone": "A",
                "rack": "01",
                "shelf": "01",
                "isPicked": false
              },
              {
                "id": 2,
                "pickingTaskId": 1,
                "productId": 100,
                "productCode": "PRD-001",
                "productName": "상품A",
                "lotId": 51,
                "lotNumber": "LOT-20240102-001",
                "quantity": 5,
                "locationCode": "A-01-02",
                "zone": "A",
                "rack": "01",
                "shelf": "02",
                "isPicked": true
              }
            ]
          }
          ```

          ## 정렬
          - 피킹 효율을 위해 위치 순서로 정렬 (Zone > Rack > Shelf)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("피킹 작업", "PICKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/picking-tasks/my-tasks - 내 피킹 작업 목록 조회 */
  public static class GetMyPickingTasks implements ApiDocsProvider {

    @Override
    public String summary() {
      return "내 피킹 작업 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **모바일 PDA > 내 작업**

          ## 기능
          현재 로그인한 사용자에게 할당된 피킹 작업 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "taskNumber": "PK-20240115-001",
                "salesOrderNumber": "SO-20240115-001",
                "status": "ASSIGNED",
                "totalItems": 5,
                "completedItems": 0,
                "priority": "HIGH",
                "createdAt": "2024-01-15T10:30:00"
              }
            ],
            "pagination": {
              "nextCursor": null,
              "hasMore": false,
              "limit": 20
            }
          }
          ```

          ## 비즈니스 규칙
          - ASSIGNED, IN_PROGRESS 상태만 조회됨
          - 완료된 작업은 조회되지 않음
          - 우선순위 높은 순으로 정렬
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
