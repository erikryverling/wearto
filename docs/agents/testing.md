# Testing

Project-specific test stack and conventions (see global testing conventions for `Should`-format naming and the fakes-over-mocks hierarchy).

## Stack

- **Runner:** JUnit Jupiter (`org.junit.jupiter.api.Test`), configured on the JUnit Platform by convention plugins.
- **Assertions & flows:** Kotest Assertions (`shouldBe`, `shouldContain`) and Turbine (`test { ... }`).
- **Coroutine dispatcher:** Annotate coroutine tests with `@ExtendWith(MainDispatcherExtension::class)` from `:test:utils`.

## Fakes, Legacy Mocks & Scope

- **Fakes & MockK:** Write new tests with in-memory fakes (using MockK `io.mockk` only when a mock fits the global fakes-over-mocks rule); migrate older `@RelaxedMockK` tests toward fakes incrementally.
- **Scope:** Unit test ViewModels, Repositories, and data/model mapping logic.
