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