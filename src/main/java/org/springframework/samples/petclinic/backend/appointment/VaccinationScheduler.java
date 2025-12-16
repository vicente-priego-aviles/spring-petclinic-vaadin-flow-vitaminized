package org.springframework.samples.petclinic.backend.appointment;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.stereotype.Component;

@Component
public class VaccinationScheduler {

    public VaccinationSchedule calculateNextVaccination(Pet pet, VaccinationType vaccinationType) {
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null");
        }

        if (vaccinationType == null) {
            throw new IllegalArgumentException("Vaccination type cannot be null");
        }

        LocalDate petBirthDate = pet.getBirthDate();
        if (petBirthDate == null) {
            throw new IllegalStateException("Pet birth date is not set");
        }

        LocalDate today = LocalDate.now();
        int petAgeInWeeks = (int) ChronoUnit.WEEKS.between(petBirthDate, today);

        if (petAgeInWeeks < 52) {
            switch (vaccinationType) {
                case RABIES:
                    if (petAgeInWeeks < 12) {
                        return new VaccinationSchedule("Too young for rabies vaccination", null);
                    } else if (petAgeInWeeks < 16) {
                        return new VaccinationSchedule("Schedule rabies vaccination",
                                                      petBirthDate.plusWeeks(16));
                    } else {
                        return new VaccinationSchedule("Overdue for rabies vaccination",
                                                      today.plusDays(7));
                    }

                case DHPP:
                    if (petAgeInWeeks < 6) {
                        return new VaccinationSchedule("Too young for DHPP vaccination", null);
                    } else if (petAgeInWeeks < 8) {
                        return new VaccinationSchedule("Schedule first DHPP dose",
                                                      petBirthDate.plusWeeks(8));
                    } else if (petAgeInWeeks < 12) {
                        return new VaccinationSchedule("Schedule second DHPP dose",
                                                      petBirthDate.plusWeeks(12));
                    } else if (petAgeInWeeks < 16) {
                        return new VaccinationSchedule("Schedule third DHPP dose",
                                                      petBirthDate.plusWeeks(16));
                    } else {
                        return new VaccinationSchedule("Complete puppy DHPP series",
                                                      today.plusDays(7));
                    }

                case BORDETELLA:
                    if (petAgeInWeeks < 8) {
                        return new VaccinationSchedule("Too young for Bordetella", null);
                    } else {
                        return new VaccinationSchedule("Schedule Bordetella vaccination",
                                                      today.plusWeeks(1));
                    }

                default:
                    throw new UnsupportedOperationException("Vaccination type not supported for young pets");
            }
        }
        else {
            switch (vaccinationType) {
                case RABIES:
                    return new VaccinationSchedule("Annual rabies booster",
                                                  today.plusYears(1));

                case DHPP:
                    return new VaccinationSchedule("Triennial DHPP booster",
                                                  today.plusYears(3));

                case BORDETELLA:
                    return new VaccinationSchedule("Annual Bordetella booster",
                                                  today.plusYears(1));

                default:
                    throw new UnsupportedOperationException("Vaccination type not supported");
            }
        }
    }
}
