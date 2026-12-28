# Progress

- Phase 1: Maven Java 21 CLI foundation and PostgreSQL schema complete.
- Phase 2: encapsulated vehicle hierarchy, typed IDs, immutable rental period and BigDecimal pricing complete.
- Phase 3: customer/admin/manager terminal workflows complete.
- Phase 4: booking overlap checks, lifecycle transitions, simulated payment and observer notifications complete.
- Phase 5: documentation and repository seams complete.

Known limitation: the demonstration runtime uses `InMemoryStore`; the JDBC schema is supplied and the repository ports are ready for a PostgreSQL adapter. Maven execution depends on Java 21/Maven being installed on the host.
