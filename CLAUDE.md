# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

- Java Spring-based inventory management system
- Single repository with multi-module structure
- **API Style**: REST API (HTTP + JSON)
  - Pagination: Cursor-based (for infinite scroll)
  - Search: LIKE search initially, migrate to search engine (Elasticsearch/OpenSearch) later
  - Real-time notifications: WebSocket or SSE
  - External integration: REST API (suppliers, delivery services)
- Project language: **Korean** (code, comments, commits, business logic)
- Documentation language: English for technical docs, Korean for business/design docs

## Module Architecture

### common module
**Purpose**: Domain logic, data access, business rules
- `domain/`: JPA entities (DB table mapping)
- `repository/`: Spring Data JPA repositories
- `service/`: Business logic interfaces and implementations
- `service/dto/`: Service DTOs (Command/Info) - business layer data transfer

### api module
**Purpose**: REST API exposure, request/response transformation
- `controller/`: REST controllers (organized by domain)
- `dto/request/`: API Request DTOs (client → server)
- `dto/response/`: API Response DTOs (server → client)
- `mock/`: Mock implementations (development phase only)

### batch module
**Purpose**: Batch jobs, scheduling
- `job/`: Batch jobs (purchase suggestions, inventory checks, etc.)
- `scheduler/`: Schedulers

### Data Flow
```
[Client] → Request DTO → [Controller] → Command DTO → [Service] → Entity → [Repository] → [DB]
[Client] ← Response DTO ← [Controller] ← Info DTO ← [Service] ← Entity ← [Repository] ← [DB]
```

### DTO Layer Separation

| Layer | DTO Type | Location | Purpose |
|-------|----------|----------|---------|
| API | Request/Response | `api/dto/` | Client contract (JSON serialization) |
| Service | Command/Info | `common/service/dto/` | Business logic transfer (inter-module contract) |
| Domain | Entity | `common/domain/` | DB mapping (persistence) |

**Rationale**:
- **Change isolation**: DB schema change → Entity only, API spec change → API DTO only
- **Separation of concerns**: API handles HTTP layer, common handles business logic
- **Reusability**: common is shared by both api and batch modules
- **Service DTO role**: Buffer between Entity and API DTO, aggregates data by business unit

## Coding Conventions

### DTO Naming

#### API DTO (api 모듈)
- **Request**: `{Action}{Domain}Request`
  - Examples: `CreateUserRequest`, `UpdateProductRequest`, `LoginRequest`
- **Response**: `{Domain}Response` or `{Domain}{Detail}Response`
  - Examples: `UserResponse`, `ProductDetailResponse`, `LoginResponse`

#### Service DTO (common module)
- **Command** (input): `{Action}{Domain}Command`
  - Examples: `CreateProductCommand`, `UpdateUserCommand`
- **Info** (output): `{Domain}Info` or `{Domain}{Detail}Info`
  - Examples: `ProductInfo`, `ProductDetailInfo`, `UserInfo`

### Package Structure
```
api/dto/request/{domain}/           # API Request DTOs
api/dto/response/{domain}/          # API Response DTOs
common/service/{domain}/            # Service interfaces & implementations
common/service/dto/{domain}/        # Service DTOs (Command/Info)
common/domain/{domain}/             # JPA Entities
common/repository/{domain}/         # Spring Data JPA repositories
```

**Example**:
```
# API Layer
api/dto/request/product/CreateProductRequest.java
api/dto/response/product/ProductResponse.java

# Service Layer
common/service/product/ProductService.java
common/service/dto/product/CreateProductCommand.java
common/service/dto/product/ProductInfo.java

# Domain Layer
common/domain/product/Product.java
common/repository/product/ProductRepository.java
```

### Local Variable Type Inference (`var`)

**Principle**: Use `var` when the type is obvious from context; avoid when it reduces readability.

**Use `var`**:
```java
var outputStream = new ByteArrayOutputStream();  // Constructor reveals type
var condition = productMapper.toCondition(criteria);  // Method name implies return type
var result = productService.getProducts(condition, page);  // Small scope, near usage
```

**Avoid `var`**:
```java
var flags = 0;          // Ambiguous: int? byte? short? long?
var list = new ArrayList<>();  // Infers List<Object>, not intended type
var data = getData();   // Method name doesn't reveal type
```

**Reference**: [OpenJDK LVTI Style Guide](https://openjdk.org/projects/amber/guides/lvti-style-guide)

### Validation

#### Principles
- **DRY (Don't Repeat Yourself)**: Use custom validation annotations to avoid duplicating validation logic across DTOs
- **Domain-driven**: Validation rules are business rules, not presentation concerns
- **Reusable**: Validation should work across API, domain entities, and batch modules
- **Declarative**: Prefer annotations over imperative validation code

#### Module Location
**Location**: `common/validation/` ✅

**Rationale**:
- Validation rules = business rules (domain layer responsibility)
- Shared across api (DTO validation), common (entity validation), and batch (input validation)
- Maintains proper dependency direction: api/batch → common
- Follows Spring Data JPA and Hibernate Validator conventions

#### Package Structure
```
common/validation/
├── annotation/              # Custom validation annotations
│   ├── ValidPhone.java
│   ├── ValidEmail.java
│   ├── ValidBusinessNumber.java
│   ├── ValidProductCode.java
│   └── ValidUsername.java
├── validator/               # Validator implementations
│   ├── PhoneValidator.java
│   ├── EmailValidator.java
│   └── BusinessNumberValidator.java
└── constants/               # Validation constants
    ├── ValidationPatterns.java  # Regex patterns
    └── ValidationMessages.java  # Error messages
```

#### Naming Conventions
- **Annotation**: `Valid{Domain}` or `Valid{Concept}`
  - Examples: `@ValidPhone`, `@ValidEmail`, `@ValidProductCode`
- **Validator**: `{Concept}Validator`
  - Examples: `PhoneValidator`, `EmailValidator`
- **Constants**: `{Category}Patterns` or `{Category}Messages`
  - Examples: `ValidationPatterns`, `ValidationMessages`

#### Implementation Guidelines

**1. Custom Annotation**
```java
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PhoneValidator.class)
public @interface ValidPhone {
    String message() default "전화번호 형식이 올바르지 않습니다 (010-XXXX-XXXX)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
```

**2. Validator Implementation**
```java
public class PhoneValidator implements ConstraintValidator<ValidPhone, String> {
    private static final Pattern PATTERN = Pattern.compile("^010-\\d{4}-\\d{4}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true; // Null handled by @NotNull
        return PATTERN.matcher(value).matches();
    }
}
```

**3. Constants (Optional)**
```java
public class ValidationPatterns {
    public static final String PHONE = "^010-\\d{4}-\\d{4}$";
    public static final String BUSINESS_NUMBER = "^\\d{3}-\\d{2}-\\d{5}$";
    public static final String PRODUCT_CODE = "^[A-Z0-9]{2,50}$";
}
```

#### Usage Examples

**API DTO**:
```java
// api/dto/request/user/CreateUserRequest.java
public class CreateUserRequest {
    @ValidUsername
    @NotBlank
    private String username;

    @ValidPhone
    private String phone;

    @ValidEmail
    @NotBlank
    private String email;
}
```

**Domain Entity**:
```java
// common/domain/user/User.java
@Entity
public class User {
    @ValidPhone
    private String phone;

    @ValidEmail
    @Column(nullable = false)
    private String email;
}
```

**Batch Input**:
```java
// batch/job/dto/UserImportDto.java
public class UserImportDto {
    @ValidPhone
    private String phone;
}
```

#### Migration Strategy
- **New code**: Use custom validation annotations from the start
- **Existing code**: Refactor when touching validation logic (Boy Scout Rule)
- **Priority**: High-frequency validations first (phone, email, business number)

## Development Approach

### API-First Development
**Principle**: Start design from API perspective, not Schema(DB).

**Rationale**:
- Schema-First: API becomes dependent on DB structure → reduced flexibility
- API-First: Focus on business requirements → only necessary data goes into Schema

**Process**:
```
Phase 1: API Design (current)
├── Implement Controller + API DTO (Request/Response)
├── Define Service interfaces (api module, uses API DTO)
└── Verify API behavior with Mock implementations (api/mock/)

Phase 2: Business Logic Implementation (future)
├── Define Service DTO (Command/Info) → common/service/dto/
├── Move Service interfaces → common/service/ (uses Service DTO)
├── Implement Entity + Repository → common/domain/, common/repository/
├── Write Service implementations → common/service/
└── Add API DTO ↔ Service DTO conversion logic in Controller
```

**Phase 1 → Phase 2 transition changes**:
- Service interfaces: `api/service/` → `common/service/`
- Service method signatures: API DTO → Service DTO (Command/Info)
- Mock implementations: Delete or move to test

**Prohibited**:
- Do NOT design Entity/tables before API implementation
- Do NOT design API responses based on DB columns

## Documentation Principles

- Compact: Remove unnecessary explanations
- Core content only
- Maximum summarization

## Response Guidelines

- Keep all responses compact and focus on core content
- **Always provide rationale**: Every action or recommendation must include the reason behind it

## Document Management

- **Version-based folder structure**: `docs/v{N}/`
- Each version contains:
  - `spec.md`: Feature-oriented specification (domain overview, business rules) - Korean
  - `policy.md`: Policy-oriented specification (processes, permissions, exceptions, SLA) - Korean
  - `api.md`: API specification (endpoints, request/response, authentication) - English
  - `erd.md`: Entity-Relationship Diagram (database schema) - Created after api.md
  - `changelog.md`: Change history (decisions, migrations) - Created after v1.0.0 release

- **Document roles**:
  - `spec.md`: What & How - System capabilities and business rules
  - `policy.md`: When & Who & Exception - Operational policies and workflows
  - `api.md`: API contracts - Endpoints, data models, authentication
  - `erd.md`: Database design - Entities, relationships, constraints

- **Document creation order**:
  1. `spec.md` - Define business rules and features
  2. `policy.md` - Define operational policies
  3. `api.md` - Design API based on spec and policy
  4. `erd.md` - Design database schema based on API
  5. Implementation - Code based on all above documents

- **Legacy folder**: `docs/legacy/` - Previous design documents with detailed scenarios
- **Versioning**: Increment on major design changes, keep previous versions for reference

## Testing

Refer to `docs/test.md` when writing tests.

- **Test Convention**: `docs/test.md` - Test principles, type classification, package structure, naming conventions, pattern examples