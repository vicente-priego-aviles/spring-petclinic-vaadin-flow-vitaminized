# Testing Best Practices Guide

## Overview

This document summarizes the testing best practices applied throughout the test suites created for the Spring PetClinic Vaadin Flow application. These practices are derived from industry standards and the refactoring work performed on the test classes.

## 1. Test Naming Conventions

### Pattern: `should_ExpectedBehavior_When_StateUnderTest`

Good test names serve as documentation and make it immediately clear what is being tested.

**Examples:**
```java
void should_SuccessfullyScheduleAppointment_When_AllValidationsPass()
void should_ThrowPetNotFoundException_When_PetDoesNotExist()
void should_ReturnEmptyList_When_NoOwnersMatchSearch()
```

**Benefits:**
- Self-documenting tests
- Clear failure messages
- Easy to understand test coverage at a glance

## 2. Test Organization with @Nested Classes

### Structure Tests Hierarchically

Use `@Nested` classes to group related tests logically.

```java
@Nested
@DisplayName("Schedule Appointment Tests")
class ScheduleAppointmentTests {

    @Nested
    @DisplayName("Happy Path Tests")
    class HappyPathTests {
        // Success scenarios
    }

    @Nested
    @DisplayName("Exception Tests")
    class ExceptionTests {
        // Error scenarios
    }
}
```

**Benefits:**
- Improved readability
- Logical grouping of related tests
- Better test reports
- Easier navigation in IDEs

## 3. Use @DisplayName for Human-Readable Descriptions

```java
@Test
@DisplayName("should successfully create owner when valid data provided")
void should_CreateOwner_When_ValidDataProvided() {
    // test implementation
}
```

**Benefits:**
- Clear test descriptions in reports
- Better documentation
- Easier to understand test purpose

## 4. Use @BeforeEach for Common Setup

### Reduce Code Duplication

```java
@BeforeEach
void setUp() {
    testOwner = createTestOwner(EXISTING_OWNER_ID, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);
    testPet = createTestPet("Buddy");
}
```

**Benefits:**
- DRY (Don't Repeat Yourself) principle
- Consistent test fixtures
- Easier maintenance

## 5. Use AssertJ for Fluent Assertions

### Prefer AssertJ Over JUnit Assertions

```java
// Instead of:
assertEquals("John", result.getFirstName());
assertTrue(result.getPets().size() > 0);

// Use:
assertThat(result.getFirstName()).isEqualTo("John");
assertThat(result.getPets()).isNotEmpty();
```

**Benefits:**
- More readable assertions
- Better failure messages
- Fluent API for chaining
- Rich set of assertion methods

## 6. Use assertAll for Multiple Assertions

### Group Related Assertions

```java
assertAll(
    () -> assertThat(result).isNotNull(),
    () -> assertThat(result.getFirstName()).isEqualTo("John"),
    () -> assertThat(result.getLastName()).isEqualTo("Doe"),
    () -> assertThat(result.getId()).isNotNull()
);
```

**Benefits:**
- All assertions are evaluated even if one fails
- Complete picture of failures
- Better debugging experience

## 7. Proper Exception Testing

### Use assertThatThrownBy (AssertJ) or assertThrows (JUnit)

```java
// AssertJ style (preferred)
assertThatThrownBy(() -> ownerService.getOwner(NON_EXISTING_OWNER_ID))
    .isInstanceOf(OwnerNotFoundException.class)
    .hasMessageContaining("Owner not found with id: " + NON_EXISTING_OWNER_ID);

// JUnit style
assertThrows(OwnerNotFoundException.class, 
    () -> ownerService.getOwner(NON_EXISTING_OWNER_ID));
```

**Avoid:**
```java
// Anti-pattern
try {
    ownerService.getOwner(1L);
    fail("Should have thrown exception");
} catch (Exception e) {
    // Expected
}
```

## 8. Use ArgumentCaptor for Mock Verification

### Verify Exact Arguments Passed to Mocks

```java
@Captor
private ArgumentCaptor<Owner> ownerCaptor;

@Test
void should_SaveOwnerWithCorrectData() {
    // ... test setup ...
    
    ownerService.createOwner(inputOwner);
    
    verify(ownerRepository).save(ownerCaptor.capture());
    Owner capturedOwner = ownerCaptor.getValue();
    
    assertThat(capturedOwner.getFirstName()).isEqualTo("John");
    assertThat(capturedOwner.getLastName()).isEqualTo("Doe");
}
```

**Benefits:**
- Verify exact data passed to dependencies
- More thorough testing
- Catch subtle bugs

## 9. Use Constants for Magic Values

### Define Constants for Repeated Values

```java
private static final Long EXISTING_OWNER_ID = 1L;
private static final Long NON_EXISTING_OWNER_ID = 999L;
private static final String DEFAULT_FIRST_NAME = "John";
private static final String DEFAULT_LAST_NAME = "Doe";
```

**Benefits:**
- Self-documenting code
- Easy to change values
- Consistent test data

## 10. Test Data Builders

### Create Helper Methods for Test Objects

```java
private Owner createTestOwner(Long id, String firstName, String lastName) {
    Owner owner = new Owner();
    owner.setFirstName(firstName);
    owner.setLastName(lastName);
    owner.setAddress(DEFAULT_ADDRESS);
    owner.setCity(DEFAULT_CITY);
    owner.setTelephone(DEFAULT_TELEPHONE);
    return owner;
}

private Pet createTestPet(String name) {
    Pet pet = new Pet();
    pet.setName(name);
    pet.setBirthDate(LocalDate.now().minusYears(2));
    return pet;
}
```

**Benefits:**
- Reusable test data creation
- Consistent test objects
- Easy to create variations

## 11. Parameterized Tests for Multiple Scenarios

### Use @ParameterizedTest for Similar Test Cases

```java
@ParameterizedTest
@EnumSource(value = VaccinationType.class, names = {"FELINE_DISTEMPER", "LEPTOSPIROSIS"})
@DisplayName("should throw exception for unsupported vaccination types")
void should_ThrowException_When_UnsupportedType(VaccinationType type) {
    Pet pet = createPetWithAge(20);
    
    assertThatThrownBy(() -> scheduler.calculateNextVaccination(pet, type))
        .isInstanceOf(UnsupportedOperationException.class);
}

@ParameterizedTest
@MethodSource("adultPetSupportedTypesProvider")
void should_HandleAllSupportedTypes_ForAdultPets(VaccinationType type, int age, String expected) {
    Pet pet = createPetWithAge(age);
    VaccinationSchedule result = scheduler.calculateNextVaccination(pet, type);
    assertThat(result.getMessage()).isEqualTo(expected);
}
```

**Benefits:**
- Reduce code duplication
- Test multiple scenarios efficiently
- Clear test data separation

## 12. Verify Mock Interactions

### Ensure Correct Methods Are Called

```java
// Verify method was called
verify(ownerRepository).findById(EXISTING_OWNER_ID);

// Verify method was never called
verify(ownerRepository, never()).save(any());

// Verify method was called with specific arguments
verify(appointmentRepository).findByPetIdAndAppointmentDateAfterAndStatusNot(
    eq(petId), any(LocalDateTime.class), eq(AppointmentStatus.CANCELLED)
);
```

## 13. Test Edge Cases and Boundaries

### Always Test Boundary Conditions

```java
@Nested
@DisplayName("Boundary Condition Tests")
class BoundaryConditionTests {

    @Test
    void should_HandleExactBoundary_Between_YoungAndAdult() {
        Pet youngPet = createPetWithAge(51);  // Just under boundary
        Pet adultPet = createPetWithAge(52);  // At boundary
        
        // Verify different behavior at boundary
    }
}
```

**Key Boundaries to Test:**
- Empty collections vs single item vs multiple items
- Null values
- Zero values
- Maximum/minimum values
- Date boundaries

## 14. Integration Test Best Practices

### Use @DataJpaTest for Repository Tests

```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class AppointmentRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @BeforeEach
    void setUp() {
        // Create test data using entityManager
        entityManager.persist(testEntity);
        entityManager.flush();
    }
}
```

**Benefits:**
- Automatic transaction rollback
- In-memory database for speed
- Real JPA behavior testing

## 15. Test Independence

### Each Test Should Be Independent

- Tests should not depend on execution order
- Each test should set up its own data
- Use `@BeforeEach` for common setup
- Clean up resources in `@AfterEach` if needed

## 16. Avoid Test Interdependencies

### Anti-patterns to Avoid

```java
// BAD: Tests depend on shared mutable state
private static int counter = 0;

@Test
void test1() {
    counter++;
    // Uses counter
}

@Test
void test2() {
    // Depends on counter from test1
}
```

## 17. Test Coverage Strategy

### Aim for Meaningful Coverage

1. **Happy Path**: Test successful scenarios first
2. **Edge Cases**: Test boundary conditions
3. **Error Cases**: Test exception handling
4. **Integration Points**: Test interactions with dependencies

### Coverage Goals

- **Unit Tests**: 80%+ line coverage, 100% branch coverage for critical logic
- **Integration Tests**: Cover all custom queries and complex operations
- **Focus on behavior, not implementation details**

## 18. Mocking Best Practices

### Mock External Dependencies Only

```java
@Mock
private OwnerRepository ownerRepository;  // External dependency - mock it

@InjectMocks
private OwnerService ownerService;  // Class under test - don't mock
```

### Use Lenient Mocking Sparingly

```java
// Prefer strict mocking (default)
when(repository.findById(1L)).thenReturn(Optional.of(entity));

// Use lenient only when necessary
lenient().when(repository.findById(anyLong())).thenReturn(Optional.empty());
```

## Summary Checklist

When writing tests, ensure you:

- [ ] Use descriptive test names following `should_When` pattern
- [ ] Organize tests with `@Nested` classes
- [ ] Add `@DisplayName` annotations
- [ ] Use `@BeforeEach` for common setup
- [ ] Use AssertJ for assertions
- [ ] Use `assertAll` for multiple assertions
- [ ] Use `assertThatThrownBy` for exception testing
- [ ] Use `ArgumentCaptor` for mock verification
- [ ] Define constants for magic values
- [ ] Create test data builders/helpers
- [ ] Use parameterized tests where appropriate
- [ ] Test edge cases and boundaries
- [ ] Verify mock interactions
- [ ] Keep tests independent
- [ ] Aim for meaningful coverage

## References

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
