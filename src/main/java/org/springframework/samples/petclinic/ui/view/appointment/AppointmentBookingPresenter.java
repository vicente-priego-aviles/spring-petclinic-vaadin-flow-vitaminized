/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package org.springframework.samples.petclinic.ui.view.appointment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.AppointmentProperties;
import org.springframework.samples.petclinic.backend.appointment.AppointmentService;
import org.springframework.samples.petclinic.backend.appointment.AppointmentType;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.OwnerRepository;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.backend.vet.VetRepository;
import org.springframework.stereotype.Component;
import com.vaadin.flow.spring.annotation.UIScope;

/**
 * Presenter for the Appointment Booking view following the MVP pattern.
 * 
 * <p>Handles business logic for booking new appointments, including
 * pet selection, vet selection, time slot availability, and validation.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentBookingView
 * @see AppointmentService
 */
@Component
@UIScope
public class AppointmentBookingPresenter {

    private final AppointmentService appointmentService;
    private final OwnerRepository ownerRepository;
    private final VetRepository vetRepository;
    private final AppointmentProperties properties;
    private AppointmentBookingView view;

    @Autowired
    public AppointmentBookingPresenter(AppointmentService appointmentService,
            OwnerRepository ownerRepository, VetRepository vetRepository,
            AppointmentProperties properties) {
        this.appointmentService = appointmentService;
        this.ownerRepository = ownerRepository;
        this.vetRepository = vetRepository;
        this.properties = properties;
    }

    /**
     * Sets the view for this presenter.
     * 
     * @param view the booking view
     */
    public void setView(AppointmentBookingView view) {
        this.view = view;
    }

    /**
     * Gets all owners for selection.
     * 
     * @return list of all owners
     */
    public List<Owner> getAllOwners() {
        return ownerRepository.findAll(PageRequest.of(0, 1000)).getContent();
    }

    /**
     * Gets all vets for selection.
     * 
     * @return list of all vets
     */
    public List<Vet> getAllVets() {
        return new ArrayList<>(vetRepository.findAll());
    }

    /**
     * Gets available time slots for a vet on a specific date.
     * 
     * @param vetId the vet ID
     * @param date the date
     * @param durationMinutes the appointment duration
     * @return list of available time slots
     */
    public List<LocalTime> getAvailableTimeSlots(Integer vetId, LocalDate date, int durationMinutes) {
        return appointmentService.getAvailableTimeSlots(vetId, date, durationMinutes);
    }

    /**
     * Gets available slots across all vets for a date.
     * 
     * @param date the date
     * @param durationMinutes the appointment duration
     * @param appointmentType the appointment type
     * @return list of available slots with vet information
     */
    public List<AppointmentService.AvailableSlot> getAvailableSlotsAllVets(LocalDate date,
            int durationMinutes, AppointmentType appointmentType) {
        return appointmentService.getAvailableSlotsAllVets(date, durationMinutes, appointmentType);
    }

    /**
     * Gets the allowed appointment durations.
     * 
     * @return list of allowed durations in minutes
     */
    public List<Integer> getAllowedDurations() {
        return properties.getAllowedDurations();
    }

    /**
     * Gets the minimum date for booking (based on min hours in advance).
     * 
     * @return the minimum booking date
     */
    public LocalDate getMinBookingDate() {
        return LocalDate.now();
    }

    /**
     * Gets the maximum date for booking (based on max months in advance).
     * 
     * @return the maximum booking date
     */
    public LocalDate getMaxBookingDate() {
        return LocalDate.now().plusMonths(properties.getMaxMonthsInAdvance());
    }

    /**
     * Books a new appointment.
     * 
     * @param pet the pet
     * @param vet the vet
     * @param date the date
     * @param time the time
     * @param duration the duration in minutes
     * @param type the appointment type
     * @param reason the reason for visit
     * @param ownerNotes optional owner notes
     * @param addToWaitlistIfUnavailable whether to add to waitlist if unavailable
     * @return the booked appointment
     */
    public Appointment bookAppointment(Pet pet, Vet vet, LocalDate date, LocalTime time,
            int duration, AppointmentType type, String reason, String ownerNotes,
            boolean addToWaitlistIfUnavailable) {
        Appointment appointment = new Appointment();
        appointment.setPet(pet);
        appointment.setVet(vet);
        appointment.setAppointmentDateTime(LocalDateTime.of(date, time));
        appointment.setDurationMinutes(duration);
        appointment.setAppointmentType(type);
        appointment.setReason(reason);
        appointment.setOwnerNotes(ownerNotes);

        return appointmentService.scheduleOrWaitlist(appointment, addToWaitlistIfUnavailable);
    }

    /**
     * Books recurring appointments.
     * 
     * @param pet the pet
     * @param vet the vet
     * @param date the start date
     * @param time the time
     * @param duration the duration in minutes
     * @param type the appointment type
     * @param reason the reason for visit
     * @param ownerNotes optional owner notes
     * @param weeks the number of weeks to repeat
     * @return list of booked appointments
     */
    public List<Appointment> bookRecurringAppointments(Pet pet, Vet vet, LocalDate date,
            LocalTime time, int duration, AppointmentType type, String reason,
            String ownerNotes, int weeks) {
        Appointment baseAppointment = new Appointment();
        baseAppointment.setPet(pet);
        baseAppointment.setVet(vet);
        baseAppointment.setAppointmentDateTime(LocalDateTime.of(date, time));
        baseAppointment.setDurationMinutes(duration);
        baseAppointment.setAppointmentType(type);
        baseAppointment.setReason(reason);
        baseAppointment.setOwnerNotes(ownerNotes);

        return appointmentService.createRecurringAppointments(baseAppointment, weeks);
    }

    /**
     * Gets the maximum weeks for recurring appointments.
     * 
     * @return the maximum weeks
     */
    public int getMaxRecurringWeeks() {
        return properties.getMaxRecurringWeeks();
    }

    /**
     * Checks if waitlist is enabled.
     * 
     * @return true if waitlist is enabled
     */
    public boolean isWaitlistEnabled() {
        return properties.isEnableWaitlist();
    }

}
