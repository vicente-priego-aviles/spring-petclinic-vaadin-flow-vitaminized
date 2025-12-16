package org.springframework.samples.petclinic.backend.appointment;

import java.time.LocalDate;

public class VaccinationSchedule {

    private final String message;
    private final LocalDate scheduledDate;

    public VaccinationSchedule(String message, LocalDate scheduledDate) {
        this.message = message;
        this.scheduledDate = scheduledDate;
    }

    public String getMessage() {
        return message;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    @Override
    public String toString() {
        return "VaccinationSchedule{" +
                "message='" + message + '\'' +
                ", scheduledDate=" + scheduledDate +
                '}';
    }
}
