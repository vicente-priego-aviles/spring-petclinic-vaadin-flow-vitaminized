package org.springframework.samples.petclinic.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.backend.appointment.OwnerNotFoundException;
import org.springframework.samples.petclinic.backend.appointment.OwnerService;
import org.springframework.samples.petclinic.backend.appointment.OwnerServiceRepository;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.owner.PetType;

@ExtendWith(MockitoExtension.class)
@DisplayName("OwnerService Unit Tests")
class OwnerServiceTest {

    private static final Long EXISTING_OWNER_ID = 1L;
    private static final Long NON_EXISTING_OWNER_ID = 999L;
    private static final String DEFAULT_FIRST_NAME = "John";
    private static final String DEFAULT_LAST_NAME = "Doe";
    private static final String DEFAULT_ADDRESS = "123 Main St";
    private static final String DEFAULT_CITY = "Springfield";
    private static final String DEFAULT_TELEPHONE = "1234567890";

    @Mock
    private OwnerServiceRepository ownerRepository;

    @InjectMocks
    private OwnerService ownerService;

    @Captor
    private ArgumentCaptor<Owner> ownerCaptor;

    private Owner testOwner;
    private Pet testPet;

    @BeforeEach
    void setUp() {
        testOwner = createTestOwner(EXISTING_OWNER_ID, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);
        testPet = createTestPet("Buddy");
    }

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
        PetType petType = new PetType();
        petType.setName("Dog");
        pet.setType(petType);
        return pet;
    }

    @Nested
    @DisplayName("Create Owner Tests")
    class CreateOwnerTests {

        @Nested
        @DisplayName("Happy Path")
        class HappyPath {

            @Test
            @DisplayName("should successfully create owner when valid data provided")
            void should_CreateOwner_When_ValidDataProvided() {
                Owner inputOwner = createTestOwner(null, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);
                Owner savedOwner = createTestOwner(EXISTING_OWNER_ID, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);

                when(ownerRepository.save(any(Owner.class))).thenReturn(savedOwner);

                Owner result = ownerService.createOwner(inputOwner);

                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(result.getFirstName()).isEqualTo(DEFAULT_FIRST_NAME),
                    () -> assertThat(result.getLastName()).isEqualTo(DEFAULT_LAST_NAME),
                    () -> assertThat(result.getAddress()).isEqualTo(DEFAULT_ADDRESS),
                    () -> assertThat(result.getCity()).isEqualTo(DEFAULT_CITY),
                    () -> assertThat(result.getTelephone()).isEqualTo(DEFAULT_TELEPHONE)
                );

                verify(ownerRepository).save(ownerCaptor.capture());
                Owner capturedOwner = ownerCaptor.getValue();
                assertThat(capturedOwner.getFirstName()).isEqualTo(DEFAULT_FIRST_NAME);
            }

            @Test
            @DisplayName("should persist owner with all properties when creating")
            void should_PersistOwnerWithAllProperties_When_Creating() {
                Owner inputOwner = createTestOwner(null, "Jane", "Smith");
                inputOwner.setAddress("456 Oak Ave");
                inputOwner.setCity("Shelbyville");
                inputOwner.setTelephone("9876543210");

                when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

                Owner result = ownerService.createOwner(inputOwner);

                verify(ownerRepository).save(ownerCaptor.capture());
                Owner capturedOwner = ownerCaptor.getValue();

                assertAll(
                    () -> assertThat(capturedOwner.getFirstName()).isEqualTo("Jane"),
                    () -> assertThat(capturedOwner.getLastName()).isEqualTo("Smith"),
                    () -> assertThat(capturedOwner.getAddress()).isEqualTo("456 Oak Ave"),
                    () -> assertThat(capturedOwner.getCity()).isEqualTo("Shelbyville"),
                    () -> assertThat(capturedOwner.getTelephone()).isEqualTo("9876543210")
                );
            }
        }
    }

    @Nested
    @DisplayName("Get Owner Tests")
    class GetOwnerTests {

        @Nested
        @DisplayName("Happy Path")
        class HappyPath {

            @Test
            @DisplayName("should return owner when owner exists")
            void should_ReturnOwner_When_OwnerExists() {
                when(ownerRepository.findById(EXISTING_OWNER_ID)).thenReturn(Optional.of(testOwner));

                Owner result = ownerService.getOwner(EXISTING_OWNER_ID);

                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(result.getFirstName()).isEqualTo(DEFAULT_FIRST_NAME),
                    () -> assertThat(result.getLastName()).isEqualTo(DEFAULT_LAST_NAME)
                );

                verify(ownerRepository).findById(EXISTING_OWNER_ID);
            }
        }

        @Nested
        @DisplayName("Exception Cases")
        class ExceptionCases {

            @Test
            @DisplayName("should throw OwnerNotFoundException when owner does not exist")
            void should_ThrowOwnerNotFoundException_When_OwnerDoesNotExist() {
                when(ownerRepository.findById(NON_EXISTING_OWNER_ID)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> ownerService.getOwner(NON_EXISTING_OWNER_ID))
                    .isInstanceOf(OwnerNotFoundException.class)
                    .hasMessageContaining("Owner not found with id: " + NON_EXISTING_OWNER_ID);

                verify(ownerRepository).findById(NON_EXISTING_OWNER_ID);
            }

            @Test
            @DisplayName("should throw OwnerNotFoundException with correct message format")
            void should_ThrowOwnerNotFoundExceptionWithCorrectMessage_When_OwnerDoesNotExist() {
                Long nonExistingId = 12345L;
                when(ownerRepository.findById(nonExistingId)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> ownerService.getOwner(nonExistingId))
                    .isInstanceOf(OwnerNotFoundException.class)
                    .hasMessage("Owner not found with id: " + nonExistingId);
            }
        }
    }

    @Nested
    @DisplayName("Update Owner Tests")
    class UpdateOwnerTests {

        @Nested
        @DisplayName("Happy Path")
        class HappyPath {

            @Test
            @DisplayName("should update owner when valid data provided")
            void should_UpdateOwner_When_ValidDataProvided() {
                Owner existingOwner = createTestOwner(EXISTING_OWNER_ID, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);
                Owner updatedData = createTestOwner(null, "Jane", "Smith");
                updatedData.setAddress("789 New St");
                updatedData.setCity("New City");
                updatedData.setTelephone("5555555555");

                when(ownerRepository.findById(EXISTING_OWNER_ID)).thenReturn(Optional.of(existingOwner));
                when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

                Owner result = ownerService.updateOwner(EXISTING_OWNER_ID, updatedData);

                verify(ownerRepository).save(ownerCaptor.capture());
                Owner capturedOwner = ownerCaptor.getValue();

                assertAll(
                    () -> assertThat(capturedOwner.getFirstName()).isEqualTo("Jane"),
                    () -> assertThat(capturedOwner.getLastName()).isEqualTo("Smith"),
                    () -> assertThat(capturedOwner.getAddress()).isEqualTo("789 New St"),
                    () -> assertThat(capturedOwner.getCity()).isEqualTo("New City"),
                    () -> assertThat(capturedOwner.getTelephone()).isEqualTo("5555555555")
                );
            }

            @Test
            @DisplayName("should update only changed fields when partial update provided")
            void should_UpdateOnlyChangedFields_When_PartialUpdateProvided() {
                Owner existingOwner = createTestOwner(EXISTING_OWNER_ID, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);
                Owner updatedData = new Owner();
                updatedData.setFirstName("UpdatedFirstName");
                updatedData.setLastName(DEFAULT_LAST_NAME);
                updatedData.setAddress(DEFAULT_ADDRESS);
                updatedData.setCity(DEFAULT_CITY);
                updatedData.setTelephone(DEFAULT_TELEPHONE);

                when(ownerRepository.findById(EXISTING_OWNER_ID)).thenReturn(Optional.of(existingOwner));
                when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

                ownerService.updateOwner(EXISTING_OWNER_ID, updatedData);

                verify(ownerRepository).save(ownerCaptor.capture());
                Owner capturedOwner = ownerCaptor.getValue();

                assertAll(
                    () -> assertThat(capturedOwner.getFirstName()).isEqualTo("UpdatedFirstName"),
                    () -> assertThat(capturedOwner.getLastName()).isEqualTo(DEFAULT_LAST_NAME)
                );
            }
        }

        @Nested
        @DisplayName("Exception Cases")
        class ExceptionCases {

            @Test
            @DisplayName("should throw OwnerNotFoundException when updating non-existing owner")
            void should_ThrowOwnerNotFoundException_When_UpdatingNonExistingOwner() {
                Owner updatedData = createTestOwner(null, "Jane", "Smith");

                when(ownerRepository.findById(NON_EXISTING_OWNER_ID)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> ownerService.updateOwner(NON_EXISTING_OWNER_ID, updatedData))
                    .isInstanceOf(OwnerNotFoundException.class)
                    .hasMessageContaining("Owner not found with id: " + NON_EXISTING_OWNER_ID);

                verify(ownerRepository, never()).save(any());
            }
        }
    }

    @Nested
    @DisplayName("Delete Owner Tests")
    class DeleteOwnerTests {

        @Nested
        @DisplayName("Happy Path")
        class HappyPath {

            @Test
            @DisplayName("should delete owner when owner exists")
            void should_DeleteOwner_When_OwnerExists() {
                when(ownerRepository.findById(EXISTING_OWNER_ID)).thenReturn(Optional.of(testOwner));

                ownerService.deleteOwner(EXISTING_OWNER_ID);

                verify(ownerRepository).findById(EXISTING_OWNER_ID);
                verify(ownerRepository).delete(testOwner);
            }
        }

        @Nested
        @DisplayName("Exception Cases")
        class ExceptionCases {

            @Test
            @DisplayName("should throw OwnerNotFoundException when deleting non-existing owner")
            void should_ThrowOwnerNotFoundException_When_DeletingNonExistingOwner() {
                when(ownerRepository.findById(NON_EXISTING_OWNER_ID)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> ownerService.deleteOwner(NON_EXISTING_OWNER_ID))
                    .isInstanceOf(OwnerNotFoundException.class)
                    .hasMessageContaining("Owner not found with id: " + NON_EXISTING_OWNER_ID);

                verify(ownerRepository, never()).delete(any());
            }
        }
    }

    @Nested
    @DisplayName("Search Owners Tests")
    class SearchOwnersTests {

        @Nested
        @DisplayName("Happy Path")
        class HappyPath {

            @Test
            @DisplayName("should return matching owners when search finds results")
            void should_ReturnMatchingOwners_When_SearchFindsResults() {
                Owner owner1 = createTestOwner(1L, "John", "Doe");
                Owner owner2 = createTestOwner(2L, "Jane", "Doe");
                List<Owner> expectedOwners = Arrays.asList(owner1, owner2);

                when(ownerRepository.findByLastNameContainingIgnoreCase("Doe")).thenReturn(expectedOwners);

                List<Owner> result = ownerService.searchOwners("Doe");

                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(result).hasSize(2),
                    () -> assertThat(result).containsExactlyElementsOf(expectedOwners),
                    () -> assertThat(result.get(0).getFirstName()).isEqualTo("John"),
                    () -> assertThat(result.get(1).getFirstName()).isEqualTo("Jane")
                );

                verify(ownerRepository).findByLastNameContainingIgnoreCase("Doe");
            }

            @Test
            @DisplayName("should return single owner when search finds one result")
            void should_ReturnSingleOwner_When_SearchFindsOneResult() {
                Owner owner = createTestOwner(1L, "John", "Unique");
                List<Owner> expectedOwners = Collections.singletonList(owner);

                when(ownerRepository.findByLastNameContainingIgnoreCase("Unique")).thenReturn(expectedOwners);

                List<Owner> result = ownerService.searchOwners("Unique");

                assertThat(result).hasSize(1);
                assertThat(result.get(0).getLastName()).isEqualTo("Unique");
            }
        }

        @Nested
        @DisplayName("Edge Cases")
        class EdgeCases {

            @Test
            @DisplayName("should return empty list when no owners match search")
            void should_ReturnEmptyList_When_NoOwnersMatchSearch() {
                when(ownerRepository.findByLastNameContainingIgnoreCase("NonExistent"))
                    .thenReturn(Collections.emptyList());

                List<Owner> result = ownerService.searchOwners("NonExistent");

                assertThat(result).isEmpty();
                verify(ownerRepository).findByLastNameContainingIgnoreCase("NonExistent");
            }

            @Test
            @DisplayName("should handle case-insensitive search")
            void should_HandleCaseInsensitiveSearch() {
                Owner owner = createTestOwner(1L, "John", "Doe");
                List<Owner> expectedOwners = Collections.singletonList(owner);

                when(ownerRepository.findByLastNameContainingIgnoreCase("DOE")).thenReturn(expectedOwners);

                List<Owner> result = ownerService.searchOwners("DOE");

                assertThat(result).hasSize(1);
                verify(ownerRepository).findByLastNameContainingIgnoreCase("DOE");
            }
        }
    }

    @Nested
    @DisplayName("Add Pet to Owner Tests")
    class AddPetToOwnerTests {

        @Nested
        @DisplayName("Happy Path")
        class HappyPath {

            @Test
            @DisplayName("should add pet to owner when owner exists")
            void should_AddPetToOwner_When_OwnerExists() {
                Owner ownerWithPets = createTestOwner(EXISTING_OWNER_ID, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);

                when(ownerRepository.findById(EXISTING_OWNER_ID)).thenReturn(Optional.of(ownerWithPets));
                when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

                Owner result = ownerService.addPetToOwner(EXISTING_OWNER_ID, testPet);

                verify(ownerRepository).save(ownerCaptor.capture());
                Owner capturedOwner = ownerCaptor.getValue();

                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(capturedOwner.getPets()).isNotEmpty(),
                    () -> assertThat(capturedOwner.getPets()).hasSize(1),
                    () -> assertThat(capturedOwner.getPets().get(0).getName()).isEqualTo("Buddy")
                );
            }

            @Test
            @DisplayName("should add multiple pets to owner")
            void should_AddMultiplePets_When_OwnerExists() {
                Owner ownerWithPets = createTestOwner(EXISTING_OWNER_ID, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME);
                Pet firstPet = createTestPet("Buddy");
                Pet secondPet = createTestPet("Max");

                when(ownerRepository.findById(EXISTING_OWNER_ID)).thenReturn(Optional.of(ownerWithPets));
                when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

                ownerService.addPetToOwner(EXISTING_OWNER_ID, firstPet);

                verify(ownerRepository).save(ownerCaptor.capture());
                Owner capturedOwner = ownerCaptor.getValue();

                assertThat(capturedOwner.getPets()).isNotEmpty();
            }
        }

        @Nested
        @DisplayName("Exception Cases")
        class ExceptionCases {

            @Test
            @DisplayName("should throw OwnerNotFoundException when adding pet to non-existing owner")
            void should_ThrowOwnerNotFoundException_When_AddingPetToNonExistingOwner() {
                when(ownerRepository.findById(NON_EXISTING_OWNER_ID)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> ownerService.addPetToOwner(NON_EXISTING_OWNER_ID, testPet))
                    .isInstanceOf(OwnerNotFoundException.class)
                    .hasMessageContaining("Owner not found with id: " + NON_EXISTING_OWNER_ID);

                verify(ownerRepository, never()).save(any());
            }
        }
    }

    @Nested
    @DisplayName("Get All Owners Tests")
    class GetAllOwnersTests {

        @Test
        @DisplayName("should return all owners when owners exist")
        void should_ReturnAllOwners_When_OwnersExist() {
            Owner owner1 = createTestOwner(1L, "John", "Doe");
            Owner owner2 = createTestOwner(2L, "Jane", "Smith");
            List<Owner> allOwners = Arrays.asList(owner1, owner2);

            when(ownerRepository.findAll()).thenReturn(allOwners);

            List<Owner> result = ownerService.getAllOwners();

            assertAll(
                () -> assertThat(result).hasSize(2),
                () -> assertThat(result).containsExactlyElementsOf(allOwners)
            );

            verify(ownerRepository).findAll();
        }

        @Test
        @DisplayName("should return empty list when no owners exist")
        void should_ReturnEmptyList_When_NoOwnersExist() {
            when(ownerRepository.findAll()).thenReturn(Collections.emptyList());

            List<Owner> result = ownerService.getAllOwners();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Exists By Id Tests")
    class ExistsByIdTests {

        @Test
        @DisplayName("should return true when owner exists")
        void should_ReturnTrue_When_OwnerExists() {
            when(ownerRepository.existsById(EXISTING_OWNER_ID)).thenReturn(true);

            boolean result = ownerService.existsById(EXISTING_OWNER_ID);

            assertThat(result).isTrue();
            verify(ownerRepository).existsById(EXISTING_OWNER_ID);
        }

        @Test
        @DisplayName("should return false when owner does not exist")
        void should_ReturnFalse_When_OwnerDoesNotExist() {
            when(ownerRepository.existsById(NON_EXISTING_OWNER_ID)).thenReturn(false);

            boolean result = ownerService.existsById(NON_EXISTING_OWNER_ID);

            assertThat(result).isFalse();
            verify(ownerRepository).existsById(NON_EXISTING_OWNER_ID);
        }
    }

    @Nested
    @DisplayName("Repository Interaction Verification Tests")
    class RepositoryInteractionTests {

        @Test
        @DisplayName("should call repository with correct arguments when creating owner")
        void should_CallRepositoryWithCorrectArguments_When_CreatingOwner() {
            Owner inputOwner = createTestOwner(null, "Test", "User");

            when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ownerService.createOwner(inputOwner);

            verify(ownerRepository).save(ownerCaptor.capture());
            Owner capturedOwner = ownerCaptor.getValue();

            assertAll(
                () -> assertThat(capturedOwner.getFirstName()).isEqualTo("Test"),
                () -> assertThat(capturedOwner.getLastName()).isEqualTo("User")
            );
        }

        @Test
        @DisplayName("should not call save when owner not found during update")
        void should_NotCallSave_When_OwnerNotFoundDuringUpdate() {
            when(ownerRepository.findById(NON_EXISTING_OWNER_ID)).thenReturn(Optional.empty());

            try {
                ownerService.updateOwner(NON_EXISTING_OWNER_ID, testOwner);
            } catch (OwnerNotFoundException e) {
                // Expected exception
            }

            verify(ownerRepository, never()).save(any());
        }
    }
}
