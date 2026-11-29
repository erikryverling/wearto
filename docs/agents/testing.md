# Testing

Project-specific test stack and conventions (see global testing conventions for `Should`-format naming and the fakes-over-mocks hierarchy).

## Stack

- **Runner:** JUnit Jupiter on the JUnit Platform (`org.junit.jupiter.api.Test`), configured by convention plugins.
- **Assertions & flows:** Kotest Assertions (`shouldBe`, `shouldContain`) and Turbine (`test { ... }`).
- **Coroutine dispatcher:** `MainDispatcherExtension` from `:test:utils`.
- **Mocking:** MockK (`io.mockk`).

## Repo Status & Scope

- **Legacy mocks:** Older unit tests use MockK (`@RelaxedMockK`, `coEvery`, `coVerify`); migrate them toward in-memory fakes incrementally and write new tests with fakes.
- **Focus:** Unit test ViewModels, Repositories, and data/model mapping logic.
