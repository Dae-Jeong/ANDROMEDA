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
- `service/`: Business logic (Service layer)
- `dto/`: Internal transfer DTOs (optional)

### api module
**Purpose**: REST API exposure, request/response transformation
- `controller/`: REST controllers (organized by domain)
- `dto/request/`: API Request DTOs (client → server)
- `dto/response/`: API Response DTOs (server → client)

### batch module
**Purpose**: Batch jobs, scheduling
- `job/`: Batch jobs (purchase suggestions, inventory checks, etc.)
- `scheduler/`: Schedulers

**Rationale**:
- Separation of concerns (API handles HTTP layer, common handles business logic)
- Reusability (common is shared by both api and batch modules)
- DTO separation: API DTOs are client contracts, Domain Entities are DB structures - separation prevents internal changes from affecting external APIs

## Coding Conventions

### DTO Naming
- **Request**: `{Action}{Domain}Request`
  - Examples: `CreateUserRequest`, `UpdateProductRequest`, `LoginRequest`
- **Response**: `{Domain}Response` or `{Domain}{Detail}Response`
  - Examples: `UserResponse`, `ProductDetailResponse`, `LoginResponse`

### Package Structure
```
api/dto/request/{domain}/      # Request DTOs by domain
api/dto/response/{domain}/     # Response DTOs by domain
common/domain/{domain}/        # Entities by domain
common/service/{domain}/       # Services by domain
```

**Example**:
```
api/dto/request/user/CreateUserRequest.java
api/dto/response/user/UserResponse.java
common/domain/user/User.java
common/service/user/UserService.java
```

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
1. Implement Controller/DTO based on `api.md` policies
2. Define Service interfaces only (return mock data)
3. After all APIs complete → derive required Schema
4. Finally implement `erd.md` + Entity + Repository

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