# ERP Analytics System
## In-Depth Technical Overview
**Architecture · Design Patterns · SOLID · GRASP · Exception Handling · Domain Modelling**

---

### Agenda
**01 System Architecture**
Modular Monolith – Ingestion, Business Logic, Presentation

**02 Design Patterns**
Adapter, Factory Method, Template Method, DTO

**03 S.O.L.I.D. Principles**
SRP, OCP, LSP, ISP, DIP in practice

**04 G.R.A.S.P. Paradigms**
Info Expert, Creator, Controller, Polymorphism, Cohesion

**05 Exception Handling**
Centralised hierarchy, severity levels, retry strategies

**06 Domain Modelling**
Abstract contracts, immutability, introspective type matching

---

## System Architecture: Modular Monolith

- **Ingestion Layer (adapters)**
  Extracts structured data (JSON, CSV, YAML) from HR, CRM, Inventory, Sales & Finance subsystems.
- **Business Logic Layer (components)**
  `DataIntegration` cleanses & deduplicates · `DataStorage` handles persistence · `AnalyticsEngine` evaluates KPIs.
- **Data Models (models)**
  Immutable data carriers (`InternalRecord`, `FinancialRecord`, `EmployeeRecord`) bridge layers without mutation risk.
- **Presentation Layer (gui)**
  Java Swing + FlatLaf renders a modern, responsive UI completely isolated from backend logic.

---

## Design Patterns

### Adapter Pattern
Uniform interface over wildly divergent external subsystems (HR (CSV), CRM (JSON), Sales (JSON), Inventory (YAML), Finance).
- `BaseAdapter` (abstract) defines `fetch()` [generic contract].
- `InternalRecord`: Universal, schema-agnostic record understood by all downstream components.
- ✔ Rest of application remains completely blind to origin, age, or schema of legacy sources.

### Factory Method
`DataStorage.getStorage(configPath)` acts as a factory — hides YAML discovery, JDBC pool creation, and credential verification. Consumers receive a ready-to-use instance.

### Template Method
Common steps (validation logging, resource init, formatting) live in the abstract layer. Child classes fill in only their specific database logic — no code duplication.

### Data Transfer Object (DTO)
`FinancialRecord` and `EmployeeRecord` carry raw values with zero business logic. Immutability guarantees no analytical engine can mutate a record in transit.

---

## S · O · L · I · D
*Five object-oriented design principles applied throughout the ERP Analytics system*

**S - Single Responsibility**
`DataStorage` = SQL only · `DataIntegration` = dedup only · `DashboardFrame` = rendering only

**O - Open / Closed**
New division? Add `LogisticsAdapter`. Zero changes to `AnalyticsEngine` or `DataIntegration`.

**L - Liskov Substitution**
`SalesRecord` & `CustomerRecord` stand in for `InternalRecord` anywhere — no if-else type checks.

**I - Interface Segregation**
No God Interfaces. Adapters expose only `fetch()` — never dummy methods for unused contracts.

**D - Dependency Inversion**
High-level logic depends on `BaseAdapter` & `InternalRecord` abstractions, never on `SalesAdapter`.

### S.O.L.I.D. Deep Dive · SRP & OCP

**Single Responsibility**
- `DataStorage.java`: SQL statements, connection logic. Zero salary validation.
- `DataIntegration.java`: Duplicate detection, empty-column analysis. No SQL awareness.
- `DashboardFrame.java`: Draws pixels. Ignorant of how metrics were computed.

**Open / Closed**
Adding third-party logistics support:
1. Create `LogisticsAdapter extends BaseAdapter`
2. Implement `fetch()` for logistics data format
3. Plugin auto-detected — zero changes to `AnalyticsEngine`
4. Zero risk to existing HR/CRM/Sales pipelines
*Core systems depend entirely on abstractions — never on concrete adapters.*

### S.O.L.I.D. Deep Dive · LSP · ISP · DIP

**L - Liskov Substitution Principle**
- `SalesRecord` and `CustomerRecord` are seamless substitutes for `InternalRecord`.
- Application iterates `InternalRecord` lists without `instanceof` type checks.
- No cascading if-else branching — polymorphic dispatch handles variation.

**I - Interface Segregation Principle**
- No monolithic `ERPDataHandler` combining UI, analytics, and database methods.
- Adapters expose only `fetch()` — the minimum required contract.
- Classes never forced to implement stub/dummy methods.

**D - Dependency Inversion Principle**
- High-level dashboard ops depend on `BaseAdapter` abstraction.
- Integration mechanisms require `List<InternalRecord>`, not `SalesRecord`.
- Concrete details are never imported into high-level policy modules.

---

## G · R · A · S · P
*General Responsibility Assignment Software Patterns*

**Information Expert**
`DataStorage` owns URIs, credentials & limits → it handles `StorageCapacityExceededError`, not the dashboard.

**Creator**
`SalesAdapter` reads JSON & holds raw sales mappings → it instantiates `SalesRecord` objects.

**Controller**
`Main` + `DashboardFrame` mediate UI → backend flow. UI never directly triggers a database scan.

**Polymorphism**
`getRecordKey()` and `save()` loops use Java instance matching — no cascading switch/case type resolution.

**High Cohesion / Low Coupling**
`gui` carries zero YAML or SQL awareness. Components are swappable without cross-layer bugs.

### G.R.A.S.P. Deep Dive · Controller & Polymorphism

**Controller Pattern — Request Flow**
User triggers Refresh → `DashboardFrame` (Controller) → Fetch via Adapters → Integrate & Dedup → Persist via `DataStorage` → `AnalyticsEngine`.
*UI layer has zero direct access to database or business logic — the controller orchestrates the entire workflow.*

**Polymorphism**
- `getRecordKey()` resolves to the correct subtype at runtime — no switch case.
- `DataStorage.save()` iterates `InternalRecord` lists and dispatches polymorphically.
- Result: lightning-fast, concise engine with no branching maintenance burden.

**High Cohesion / Low Coupling**
- `gui` package: knows Swing + FlatLaf. Zero YAML or SQL awareness.
- `components` package: pure business logic. No UI or adapter knowledge.
- Replace JDBC with a new database driver → zero `gui` changes required.

---

## Exception Handling · Centralized Hierarchy

`ERPBaseException` (extends `RuntimeException` · `severity` field)
- **`DataIntegrationError`**: Logs malformed rows, skips bad fields, process continues.
- **`StorageCapacityExceededError`**: Fires predictively before write if limits breached.
- **`DataSourceUnavailableError`**: Bundles exponential backoff retry strategy.

- **No throws clutter**: RuntimeException chain — zero boilerplate throws declarations on every method.
- **Graceful degradation**: `DataIntegrationError` lets the broader file load succeed despite bad rows.
- **Auto-severity tagging**: `severity` property on `ERPBaseException` → auto-pushed to Java Logger on instantiation.
- **Predictive defence**: `StorageCapacityExceededError` fires before the dangerous write, not after.

---

## Domain Modelling · Contracts & Immutability

### Abstract Contracts
- `BaseAdapter` enforces abstract `fetch()` — every future adapter guaranteed to conform.
- Contract defined once; new subsystems simply implement it, no core changes.
- `InternalRecord` follows immutability akin to modern Java Records.
- Eradicates boilerplate getter/setter code via structural immutability.
- State modification post-creation is architecturally impossible.

### Introspective Type Matching
- **Reflection (Dedup Phase)**: `Field.get()` validates fields dynamically — dedup algorithm runs agnostic of the root record class type without hardcoded field names.
- **Pattern Matching (Persistence Phase)**: `instanceof EmployeeRecord e` — modern Java pattern matching injects type safety automatically during large-scale persistence without manual typecasting.

---

## Full System – End-to-End Data Flow

1. **External Subsystems**: HR · CRM · Sales · Finance · Inventory
2. **Adapters Layer**: `BaseAdapter` → `fetch()` (CSV/JSON/YAML)
3. **DataIntegration**: Cleanse, Deduplicate, Validate
4. **DataStorage**: JDBC Pools, SQL Persistence, Capacity Check
5. **Analytics Engine**: KPI Metrics, Threshold Alerts, Aggregations
6. **Dashboard (GUI)**: Java Swing, FlatLaf UI, User Interaction
- *`models` package* — Immutable `InternalRecord` carriers flow between all layers with zero mutation risk.
- *`ERPBaseException` hierarchy* — `DataIntegrationError` · `StorageCapacityExceededError` · `DataSourceUnavailableError` (with retry backoff).

---

### Key Takeaways
- 📦 **Modular Monolith**: Clean separation of ingestion, logic, and UI enables independent evolution.
- 🔌 **Adapter + Factory**: Legacy system heterogeneity absorbed at the perimeter; core remains pristine.
- 📐 **SOLID Principles**: Every class has one job, extensions never modify existing code, and abstractions rule.
- 🧠 **GRASP Paradigms**: Responsibilities assigned to classes that naturally own the information.
- 🛡️ **Exception Strategy**: Centralized hierarchy with severity tagging and predictive capacity guards.
- 🏗️ **Domain Modelling**: Reflection + pattern matching enable type-safe, boilerplate-free record handling.
