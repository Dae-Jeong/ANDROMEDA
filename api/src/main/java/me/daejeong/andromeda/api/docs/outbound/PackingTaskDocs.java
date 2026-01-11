package me.daejeong.andromeda.api.docs.outbound;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 패킹 작업 관리 API 문서 */
public final class PackingTaskDocs {

  private PackingTaskDocs() {}

  /** GET /api/v1/packing-tasks - 패킹 작업 목록 조회 */
  public static class GetPackingTasks implements ApiDocsProvider {

    @Override
    public String summary() {
      return "패킹 작업 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 패킹 관리** - 패킹 작업 목록 테이블

          ## 기능
          검색 조건에 맞는 패킹 작업 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `status` | string | X | 작업 상태 (PENDING, ASSIGNED, IN_PROGRESS, COMPLETED) |
          | `assigneeId` | long | X | 담당자 ID로 필터링 |
          | `pickingTaskId` | long | X | 피킹 작업 ID로 필터링 |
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
                "taskNumber": "PA-20240115-001",
                "pickingTaskId": 10,
                "pickingTaskNumber": "PK-20240115-001",
                "salesOrderNumber": "SO-20240115-001",
                "status": "PENDING",
                "assigneeId": null,
                "assigneeName": null,
                "boxCount": 0,
                "priority": "NORMAL",
                "createdAt": "2024-01-15T12:00:00"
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
          - `PENDING`: 대기 중 (패커 미할당)
          - `ASSIGNED`: 할당됨 (패커 할당 완료)
          - `IN_PROGRESS`: 진행 중 (패킹 작업 중)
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

  /** GET /api/v1/packing-tasks/{id} - 패킹 작업 상세 조회 */
  public static class GetPackingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "패킹 작업 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 패킹 관리 > 상세**

          ## 기능
          특정 패킹 작업의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 패킹 작업 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PA-20240115-001",
              "pickingTaskId": 10,
              "pickingTaskNumber": "PK-20240115-001",
              "salesOrderId": 5,
              "salesOrderNumber": "SO-20240115-001",
              "status": "IN_PROGRESS",
              "assigneeId": 5,
              "assigneeName": "홍길동",
              "boxCount": 2,
              "totalWeight": 5.5,
              "priority": "HIGH",
              "startedAt": "2024-01-15T13:00:00",
              "completedAt": null,
              "memo": "이중 포장 필요",
              "createdAt": "2024-01-15T12:00:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("패킹 작업", "PACKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/packing-tasks - 패킹 작업 생성 */
  public static class CreatePackingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "패킹 작업 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 패킹 관리 > 신규 생성**

          ## 기능
          새로운 패킹 작업을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `pickingTaskId` | long | O | 피킹 작업 ID |
          | `priority` | string | X | 우선순위 (LOW, NORMAL, HIGH, URGENT) |
          | `memo` | string | X | 메모 |

          ## 요청 예시
          ```json
          {
            "pickingTaskId": 10,
            "priority": "NORMAL",
            "memo": "이중 포장 필요"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PA-20240115-001",
              "pickingTaskId": 10,
              "pickingTaskNumber": "PK-20240115-001",
              "status": "PENDING",
              "priority": "NORMAL",
              "createdAt": "2024-01-15T12:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 피킹 작업이 COMPLETED 상태여야 생성 가능
          - 작업번호는 자동 생성됨 (PA-YYYYMMDD-NNN)
          - 초기 상태는 PENDING
          - 피킹 완료 시 자동 생성 옵션 있음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/packing-tasks/{id}/assign - 패커 할당 */
  public static class AssignPackingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "패커 할당";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 패킹 관리 > 할당**

          ## 기능
          패킹 작업에 담당자(패커)를 할당합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 패킹 작업 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `assigneeId` | long | O | 담당자(패커) ID |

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
              "taskNumber": "PA-20240115-001",
              "status": "ASSIGNED",
              "assigneeId": 5,
              "assigneeName": "홍길동",
              "assignedAt": "2024-01-15T12:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 할당 가능
          - 할당 시 상태가 ASSIGNED로 변경됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("패킹 작업", "PACKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/packing-tasks/{id}/start - 패킹 시작 */
  public static class StartPackingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "패킹 시작";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 패킹 관리 > 시작**

          ## 기능
          패킹 작업을 시작합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 패킹 작업 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PA-20240115-001",
              "status": "IN_PROGRESS",
              "startedAt": "2024-01-15T13:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - ASSIGNED 상태에서만 시작 가능
          - 할당된 담당자만 시작 가능
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("패킹 작업", "PACKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/packing-tasks/{id}/complete - 패킹 완료 */
  public static class CompletePackingTask implements ApiDocsProvider {

    @Override
    public String summary() {
      return "패킹 완료";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 패킹 관리 > 완료**

          ## 기능
          패킹 작업을 완료 처리합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 패킹 작업 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `boxCount` | int | O | 박스 수량 |
          | `totalWeight` | decimal | X | 총 중량 (kg) |
          | `memo` | string | X | 완료 메모 |

          ## 요청 예시
          ```json
          {
            "boxCount": 2,
            "totalWeight": 5.5,
            "memo": "이중 포장 완료"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "taskNumber": "PA-20240115-001",
              "status": "COMPLETED",
              "boxCount": 2,
              "totalWeight": 5.5,
              "completedAt": "2024-01-15T14:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - IN_PROGRESS 상태에서만 완료 가능
          - 박스 수량 필수 입력
          - 완료 시 출고 배송 자동 생성 가능 (설정에 따라)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("패킹 작업", "PACKING_TASK_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/packing-tasks/my-tasks - 내 패킹 작업 목록 조회 */
  public static class GetMyPackingTasks implements ApiDocsProvider {

    @Override
    public String summary() {
      return "내 패킹 작업 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 내 작업**

          ## 기능
          현재 로그인한 사용자에게 할당된 패킹 작업 목록을 조회합니다.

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
                "taskNumber": "PA-20240115-001",
                "pickingTaskNumber": "PK-20240115-001",
                "salesOrderNumber": "SO-20240115-001",
                "status": "ASSIGNED",
                "priority": "HIGH",
                "createdAt": "2024-01-15T12:00:00"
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
          - 우선순위 높은 순으로 정렬
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
