package org.springframework.samples.petclinic.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.time.LocalDate;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.samples.petclinic.backend.appointment.VaccinationSchedule;
import org.springframework.samples.petclinic.backend.appointment.VaccinationScheduler;
import org.springframework.samples.petclinic.backend.appointment.VaccinationType;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.owner.PetType;

@DisplayName("VaccinationScheduler Tests - 100% Branch Coverage")
class VaccinationSchedulerTest {

    private VaccinationScheduler vaccinationScheduler;
    private PetType dogType;

    @BeforeEach
    void setUp() {
        vaccinationScheduler = new VaccinationScheduler();
        dogType = new PetType();
        dogType.setName("Dog");
    }

    private Pet createPetWithAge(int weeksOld) {
        Pet pet = new Pet();
        pet.setName("TestPet");
        pet.setBirthDate(LocalDate.now().minusWeeks(weeksOld));
        pet.setType(dogType);
        return pet;
    }

    @Nested
    @DisplayName("Input Validation Tests")
    class InputValidationTests {

        @Test
        @DisplayName("should throw IllegalArgumentException when pet is null")
        void should_ThrowIllegalArgumentException_When_PetIsNull() {
            assertThatThrownBy(() -> vaccinationScheduler.calculateNextVaccination(null, VaccinationType.RABIES))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pet cannot be null");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when vaccination type is null")
        void should_ThrowIllegalArgumentException_When_VaccinationTypeIsNull() {
            Pet pet = createPetWithAge(20);

            assertThatThrownBy(() -> vaccinationScheduler.calculateNextVaccination(pet, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Vaccination type cannot be null");
        }

        @Test
        @DisplayName("should throw IllegalStateException when pet birth date is null")
        void should_ThrowIllegalStateException_When_PetBirthDateIsNull() {
            Pet pet = new Pet();
            pet.setName("TestPet");
            pet.setType(dogType);

            assertThatThrownBy(() -> vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Pet birth date is not set");
        }
    }

    @Nested
    @DisplayName("Young Pet (< 52 weeks) - RABIES Vaccination Tests")
    class YoungPetRabiesTests {

        @Test
        @DisplayName("should return too young message when pet is less than 12 weeks old for RABIES")
        void should_ReturnTooYoungMessage_When_PetLessThan12WeeksForRabies() {
            Pet pet = createPetWithAge(10);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Too young for rabies vaccination"),
                () -> assertThat(result.getScheduledDate()).isNull()
            );
        }

        @Test
        @DisplayName("should return too young message when pet is exactly 11 weeks old for RABIES")
        void should_ReturnTooYoungMessage_When_PetExactly11WeeksForRabies() {
            Pet pet = createPetWithAge(11);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Too young for rabies vaccination"),
                () -> assertThat(result.getScheduledDate()).isNull()
            );
        }

        @Test
        @DisplayName("should schedule rabies vaccination when pet is 12-15 weeks old")
        void should_ScheduleRabiesVaccination_When_Pet12To15Weeks() {
            Pet pet = createPetWithAge(12);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(16);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule rabies vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule rabies vaccination when pet is exactly 15 weeks old")
        void should_ScheduleRabiesVaccination_When_PetExactly15Weeks() {
            Pet pet = createPetWithAge(15);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(16);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule rabies vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should return overdue message when pet is 16+ weeks old but under 52 weeks for RABIES")
        void should_ReturnOverdueMessage_When_Pet16PlusWeeksForRabies() {
            Pet pet = createPetWithAge(20);
            LocalDate expectedDate = LocalDate.now().plusDays(7);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Overdue for rabies vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should return overdue message when pet is exactly 16 weeks old for RABIES")
        void should_ReturnOverdueMessage_When_PetExactly16WeeksForRabies() {
            Pet pet = createPetWithAge(16);
            LocalDate expectedDate = LocalDate.now().plusDays(7);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Overdue for rabies vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should return overdue message when pet is 51 weeks old for RABIES")
        void should_ReturnOverdueMessage_When_Pet51WeeksForRabies() {
            Pet pet = createPetWithAge(51);
            LocalDate expectedDate = LocalDate.now().plusDays(7);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Overdue for rabies vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }
    }

    @Nested
    @DisplayName("Young Pet (< 52 weeks) - DHPP Vaccination Tests")
    class YoungPetDhppTests {

        @Test
        @DisplayName("should return too young message when pet is less than 6 weeks old for DHPP")
        void should_ReturnTooYoungMessage_When_PetLessThan6WeeksForDhpp() {
            Pet pet = createPetWithAge(4);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Too young for DHPP vaccination"),
                () -> assertThat(result.getScheduledDate()).isNull()
            );
        }

        @Test
        @DisplayName("should return too young message when pet is exactly 5 weeks old for DHPP")
        void should_ReturnTooYoungMessage_When_PetExactly5WeeksForDhpp() {
            Pet pet = createPetWithAge(5);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Too young for DHPP vaccination"),
                () -> assertThat(result.getScheduledDate()).isNull()
            );
        }

        @Test
        @DisplayName("should schedule first DHPP dose when pet is 6-7 weeks old")
        void should_ScheduleFirstDhppDose_When_Pet6To7Weeks() {
            Pet pet = createPetWithAge(6);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(8);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule first DHPP dose"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule first DHPP dose when pet is exactly 7 weeks old")
        void should_ScheduleFirstDhppDose_When_PetExactly7Weeks() {
            Pet pet = createPetWithAge(7);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(8);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule first DHPP dose"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule second DHPP dose when pet is 8-11 weeks old")
        void should_ScheduleSecondDhppDose_When_Pet8To11Weeks() {
            Pet pet = createPetWithAge(8);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(12);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule second DHPP dose"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule second DHPP dose when pet is exactly 11 weeks old")
        void should_ScheduleSecondDhppDose_When_PetExactly11Weeks() {
            Pet pet = createPetWithAge(11);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(12);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule second DHPP dose"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule third DHPP dose when pet is 12-15 weeks old")
        void should_ScheduleThirdDhppDose_When_Pet12To15Weeks() {
            Pet pet = createPetWithAge(12);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(16);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule third DHPP dose"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule third DHPP dose when pet is exactly 15 weeks old")
        void should_ScheduleThirdDhppDose_When_PetExactly15Weeks() {
            Pet pet = createPetWithAge(15);
            LocalDate expectedDate = pet.getBirthDate().plusWeeks(16);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule third DHPP dose"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should complete puppy DHPP series when pet is 16+ weeks old but under 52 weeks")
        void should_CompletePuppyDhppSeries_When_Pet16PlusWeeks() {
            Pet pet = createPetWithAge(20);
            LocalDate expectedDate = LocalDate.now().plusDays(7);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Complete puppy DHPP series"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should complete puppy DHPP series when pet is exactly 16 weeks old")
        void should_CompletePuppyDhppSeries_When_PetExactly16Weeks() {
            Pet pet = createPetWithAge(16);
            LocalDate expectedDate = LocalDate.now().plusDays(7);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Complete puppy DHPP series"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should complete puppy DHPP series when pet is 51 weeks old")
        void should_CompletePuppyDhppSeries_When_Pet51Weeks() {
            Pet pet = createPetWithAge(51);
            LocalDate expectedDate = LocalDate.now().plusDays(7);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Complete puppy DHPP series"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }
    }

    @Nested
    @DisplayName("Young Pet (< 52 weeks) - BORDETELLA Vaccination Tests")
    class YoungPetBordetellaTests {

        @Test
        @DisplayName("should return too young message when pet is less than 8 weeks old for BORDETELLA")
        void should_ReturnTooYoungMessage_When_PetLessThan8WeeksForBordetella() {
            Pet pet = createPetWithAge(6);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Too young for Bordetella"),
                () -> assertThat(result.getScheduledDate()).isNull()
            );
        }

        @Test
        @DisplayName("should return too young message when pet is exactly 7 weeks old for BORDETELLA")
        void should_ReturnTooYoungMessage_When_PetExactly7WeeksForBordetella() {
            Pet pet = createPetWithAge(7);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Too young for Bordetella"),
                () -> assertThat(result.getScheduledDate()).isNull()
            );
        }

        @Test
        @DisplayName("should schedule Bordetella vaccination when pet is 8+ weeks old but under 52 weeks")
        void should_ScheduleBordetellaVaccination_When_Pet8PlusWeeks() {
            Pet pet = createPetWithAge(10);
            LocalDate expectedDate = LocalDate.now().plusWeeks(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule Bordetella vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule Bordetella vaccination when pet is exactly 8 weeks old")
        void should_ScheduleBordetellaVaccination_When_PetExactly8Weeks() {
            Pet pet = createPetWithAge(8);
            LocalDate expectedDate = LocalDate.now().plusWeeks(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule Bordetella vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should schedule Bordetella vaccination when pet is 51 weeks old")
        void should_ScheduleBordetellaVaccination_When_Pet51Weeks() {
            Pet pet = createPetWithAge(51);
            LocalDate expectedDate = LocalDate.now().plusWeeks(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Schedule Bordetella vaccination"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }
    }

    @Nested
    @DisplayName("Young Pet (< 52 weeks) - Unsupported Vaccination Type Tests")
    class YoungPetUnsupportedTypeTests {

        @ParameterizedTest
        @EnumSource(value = VaccinationType.class, names = {"FELINE_DISTEMPER", "LEPTOSPIROSIS", "LYME", "CANINE_INFLUENZA"})
        @DisplayName("should throw UnsupportedOperationException for unsupported vaccination types in young pets")
        void should_ThrowUnsupportedOperationException_When_UnsupportedTypeForYoungPet(VaccinationType type) {
            Pet pet = createPetWithAge(20);

            assertThatThrownBy(() -> vaccinationScheduler.calculateNextVaccination(pet, type))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Vaccination type not supported for young pets");
        }
    }

    @Nested
    @DisplayName("Adult Pet (>= 52 weeks) - RABIES Vaccination Tests")
    class AdultPetRabiesTests {

        @Test
        @DisplayName("should return annual rabies booster for adult pet")
        void should_ReturnAnnualRabiesBooster_When_AdultPet() {
            Pet pet = createPetWithAge(52);
            LocalDate expectedDate = LocalDate.now().plusYears(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Annual rabies booster"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should return annual rabies booster for pet exactly 52 weeks old")
        void should_ReturnAnnualRabiesBooster_When_PetExactly52Weeks() {
            Pet pet = createPetWithAge(52);
            LocalDate expectedDate = LocalDate.now().plusYears(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Annual rabies booster"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should return annual rabies booster for senior pet")
        void should_ReturnAnnualRabiesBooster_When_SeniorPet() {
            Pet pet = createPetWithAge(520);
            LocalDate expectedDate = LocalDate.now().plusYears(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Annual rabies booster"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }
    }

    @Nested
    @DisplayName("Adult Pet (>= 52 weeks) - DHPP Vaccination Tests")
    class AdultPetDhppTests {

        @Test
        @DisplayName("should return triennial DHPP booster for adult pet")
        void should_ReturnTriennialDhppBooster_When_AdultPet() {
            Pet pet = createPetWithAge(100);
            LocalDate expectedDate = LocalDate.now().plusYears(3);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Triennial DHPP booster"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should return triennial DHPP booster for pet exactly 52 weeks old")
        void should_ReturnTriennialDhppBooster_When_PetExactly52Weeks() {
            Pet pet = createPetWithAge(52);
            LocalDate expectedDate = LocalDate.now().plusYears(3);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Triennial DHPP booster"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }
    }

    @Nested
    @DisplayName("Adult Pet (>= 52 weeks) - BORDETELLA Vaccination Tests")
    class AdultPetBordetellaTests {

        @Test
        @DisplayName("should return annual Bordetella booster for adult pet")
        void should_ReturnAnnualBordetellaBooster_When_AdultPet() {
            Pet pet = createPetWithAge(100);
            LocalDate expectedDate = LocalDate.now().plusYears(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Annual Bordetella booster"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }

        @Test
        @DisplayName("should return annual Bordetella booster for pet exactly 52 weeks old")
        void should_ReturnAnnualBordetellaBooster_When_PetExactly52Weeks() {
            Pet pet = createPetWithAge(52);
            LocalDate expectedDate = LocalDate.now().plusYears(1);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(result.getMessage()).isEqualTo("Annual Bordetella booster"),
                () -> assertThat(result.getScheduledDate()).isEqualTo(expectedDate)
            );
        }
    }

    @Nested
    @DisplayName("Adult Pet (>= 52 weeks) - Unsupported Vaccination Type Tests")
    class AdultPetUnsupportedTypeTests {

        @ParameterizedTest
        @EnumSource(value = VaccinationType.class, names = {"FELINE_DISTEMPER", "LEPTOSPIROSIS", "LYME", "CANINE_INFLUENZA"})
        @DisplayName("should throw UnsupportedOperationException for unsupported vaccination types in adult pets")
        void should_ThrowUnsupportedOperationException_When_UnsupportedTypeForAdultPet(VaccinationType type) {
            Pet pet = createPetWithAge(100);

            assertThatThrownBy(() -> vaccinationScheduler.calculateNextVaccination(pet, type))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Vaccination type not supported");
        }
    }

    @Nested
    @DisplayName("Boundary Condition Tests")
    class BoundaryConditionTests {

        @Test
        @DisplayName("should handle pet at exact boundary between young and adult (51 vs 52 weeks)")
        void should_HandleExactBoundary_Between_YoungAndAdult() {
            Pet youngPet = createPetWithAge(51);
            Pet adultPet = createPetWithAge(52);

            VaccinationSchedule youngResult = vaccinationScheduler.calculateNextVaccination(youngPet, VaccinationType.RABIES);
            VaccinationSchedule adultResult = vaccinationScheduler.calculateNextVaccination(adultPet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(youngResult.getMessage()).isEqualTo("Overdue for rabies vaccination"),
                () -> assertThat(adultResult.getMessage()).isEqualTo("Annual rabies booster")
            );
        }

        @Test
        @DisplayName("should handle DHPP boundary at 6 weeks (5 vs 6)")
        void should_HandleDhppBoundary_At6Weeks() {
            Pet tooYoungPet = createPetWithAge(5);
            Pet readyPet = createPetWithAge(6);

            VaccinationSchedule tooYoungResult = vaccinationScheduler.calculateNextVaccination(tooYoungPet, VaccinationType.DHPP);
            VaccinationSchedule readyResult = vaccinationScheduler.calculateNextVaccination(readyPet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(tooYoungResult.getMessage()).isEqualTo("Too young for DHPP vaccination"),
                () -> assertThat(readyResult.getMessage()).isEqualTo("Schedule first DHPP dose")
            );
        }

        @Test
        @DisplayName("should handle DHPP boundary at 8 weeks (7 vs 8)")
        void should_HandleDhppBoundary_At8Weeks() {
            Pet firstDosePet = createPetWithAge(7);
            Pet secondDosePet = createPetWithAge(8);

            VaccinationSchedule firstDoseResult = vaccinationScheduler.calculateNextVaccination(firstDosePet, VaccinationType.DHPP);
            VaccinationSchedule secondDoseResult = vaccinationScheduler.calculateNextVaccination(secondDosePet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(firstDoseResult.getMessage()).isEqualTo("Schedule first DHPP dose"),
                () -> assertThat(secondDoseResult.getMessage()).isEqualTo("Schedule second DHPP dose")
            );
        }

        @Test
        @DisplayName("should handle DHPP boundary at 12 weeks (11 vs 12)")
        void should_HandleDhppBoundary_At12Weeks() {
            Pet secondDosePet = createPetWithAge(11);
            Pet thirdDosePet = createPetWithAge(12);

            VaccinationSchedule secondDoseResult = vaccinationScheduler.calculateNextVaccination(secondDosePet, VaccinationType.DHPP);
            VaccinationSchedule thirdDoseResult = vaccinationScheduler.calculateNextVaccination(thirdDosePet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(secondDoseResult.getMessage()).isEqualTo("Schedule second DHPP dose"),
                () -> assertThat(thirdDoseResult.getMessage()).isEqualTo("Schedule third DHPP dose")
            );
        }

        @Test
        @DisplayName("should handle DHPP boundary at 16 weeks (15 vs 16)")
        void should_HandleDhppBoundary_At16Weeks() {
            Pet thirdDosePet = createPetWithAge(15);
            Pet completePet = createPetWithAge(16);

            VaccinationSchedule thirdDoseResult = vaccinationScheduler.calculateNextVaccination(thirdDosePet, VaccinationType.DHPP);
            VaccinationSchedule completeResult = vaccinationScheduler.calculateNextVaccination(completePet, VaccinationType.DHPP);

            assertAll(
                () -> assertThat(thirdDoseResult.getMessage()).isEqualTo("Schedule third DHPP dose"),
                () -> assertThat(completeResult.getMessage()).isEqualTo("Complete puppy DHPP series")
            );
        }

        @Test
        @DisplayName("should handle RABIES boundary at 12 weeks (11 vs 12)")
        void should_HandleRabiesBoundary_At12Weeks() {
            Pet tooYoungPet = createPetWithAge(11);
            Pet readyPet = createPetWithAge(12);

            VaccinationSchedule tooYoungResult = vaccinationScheduler.calculateNextVaccination(tooYoungPet, VaccinationType.RABIES);
            VaccinationSchedule readyResult = vaccinationScheduler.calculateNextVaccination(readyPet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(tooYoungResult.getMessage()).isEqualTo("Too young for rabies vaccination"),
                () -> assertThat(readyResult.getMessage()).isEqualTo("Schedule rabies vaccination")
            );
        }

        @Test
        @DisplayName("should handle RABIES boundary at 16 weeks (15 vs 16)")
        void should_HandleRabiesBoundary_At16Weeks() {
            Pet schedulePet = createPetWithAge(15);
            Pet overduePet = createPetWithAge(16);

            VaccinationSchedule scheduleResult = vaccinationScheduler.calculateNextVaccination(schedulePet, VaccinationType.RABIES);
            VaccinationSchedule overdueResult = vaccinationScheduler.calculateNextVaccination(overduePet, VaccinationType.RABIES);

            assertAll(
                () -> assertThat(scheduleResult.getMessage()).isEqualTo("Schedule rabies vaccination"),
                () -> assertThat(overdueResult.getMessage()).isEqualTo("Overdue for rabies vaccination")
            );
        }

        @Test
        @DisplayName("should handle BORDETELLA boundary at 8 weeks (7 vs 8)")
        void should_HandleBordetellaBoundary_At8Weeks() {
            Pet tooYoungPet = createPetWithAge(7);
            Pet readyPet = createPetWithAge(8);

            VaccinationSchedule tooYoungResult = vaccinationScheduler.calculateNextVaccination(tooYoungPet, VaccinationType.BORDETELLA);
            VaccinationSchedule readyResult = vaccinationScheduler.calculateNextVaccination(readyPet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(tooYoungResult.getMessage()).isEqualTo("Too young for Bordetella"),
                () -> assertThat(readyResult.getMessage()).isEqualTo("Schedule Bordetella vaccination")
            );
        }
    }

    @Nested
    @DisplayName("Parameterized Tests for All Supported Types")
    class ParameterizedSupportedTypesTests {

        static Stream<Arguments> youngPetSupportedTypesProvider() {
            return Stream.of(
                Arguments.of(VaccinationType.RABIES, 20, "Overdue for rabies vaccination"),
                Arguments.of(VaccinationType.DHPP, 20, "Complete puppy DHPP series"),
                Arguments.of(VaccinationType.BORDETELLA, 20, "Schedule Bordetella vaccination")
            );
        }

        @ParameterizedTest
        @MethodSource("youngPetSupportedTypesProvider")
        @DisplayName("should handle all supported vaccination types for young pets")
        void should_HandleAllSupportedTypes_ForYoungPets(VaccinationType type, int ageInWeeks, String expectedMessage) {
            Pet pet = createPetWithAge(ageInWeeks);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, type);

            assertThat(result.getMessage()).isEqualTo(expectedMessage);
        }

        static Stream<Arguments> adultPetSupportedTypesProvider() {
            return Stream.of(
                Arguments.of(VaccinationType.RABIES, 100, "Annual rabies booster"),
                Arguments.of(VaccinationType.DHPP, 100, "Triennial DHPP booster"),
                Arguments.of(VaccinationType.BORDETELLA, 100, "Annual Bordetella booster")
            );
        }

        @ParameterizedTest
        @MethodSource("adultPetSupportedTypesProvider")
        @DisplayName("should handle all supported vaccination types for adult pets")
        void should_HandleAllSupportedTypes_ForAdultPets(VaccinationType type, int ageInWeeks, String expectedMessage) {
            Pet pet = createPetWithAge(ageInWeeks);

            VaccinationSchedule result = vaccinationScheduler.calculateNextVaccination(pet, type);

            assertThat(result.getMessage()).isEqualTo(expectedMessage);
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("should handle newborn pet (0 weeks old)")
        void should_HandleNewbornPet() {
            Pet pet = createPetWithAge(0);

            VaccinationSchedule rabiesResult = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);
            VaccinationSchedule dhppResult = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);
            VaccinationSchedule bordetellaResult = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(rabiesResult.getMessage()).isEqualTo("Too young for rabies vaccination"),
                () -> assertThat(dhppResult.getMessage()).isEqualTo("Too young for DHPP vaccination"),
                () -> assertThat(bordetellaResult.getMessage()).isEqualTo("Too young for Bordetella")
            );
        }

        @Test
        @DisplayName("should handle very old pet (10 years)")
        void should_HandleVeryOldPet() {
            Pet pet = createPetWithAge(520);

            VaccinationSchedule rabiesResult = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.RABIES);
            VaccinationSchedule dhppResult = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.DHPP);
            VaccinationSchedule bordetellaResult = vaccinationScheduler.calculateNextVaccination(pet, VaccinationType.BORDETELLA);

            assertAll(
                () -> assertThat(rabiesResult.getMessage()).isEqualTo("Annual rabies booster"),
                () -> assertThat(dhppResult.getMessage()).isEqualTo("Triennial DHPP booster"),
                () -> assertThat(bordetellaResult.getMessage()).isEqualTo("Annual Bordetella booster")
            );
        }
    }
}
