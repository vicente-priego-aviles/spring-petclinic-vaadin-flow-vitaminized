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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.AppointmentService;
import org.springframework.samples.petclinic.backend.appointment.AppointmentStatus;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.backend.vet.VetRepository;
import org.springframework.stereotype.Component;
import com.vaadin.flow.spring.annotation.UIScope;

/**
 * Presenter for the Appointment Calendar view following the MVP pattern.
 * 
 * <p>Handles business logic for displaying appointments in a calendar format,
 * including filtering by vet, status, and date range.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentCalendarView
 * @see AppointmentService
 */
@Component
@UIScope
public class AppointmentCalendarPresenter {

    private final AppointmentService appointmentService;
    private final VetRepository vetRepository;
    private AppointmentCalendarView view;

    @Autowired
    public AppointmentCalendarPresenter(AppointmentService appointmentService, VetRepository vetRepository) {
        this.appointmentService = appointmentService;
        this.vetRepository = vetRepository;
    }

    /**
     * Sets the view for this presenter.
     * 
     * @param view the calendar view
     */
    public void setView(AppointmentCalendarView view) {
        this.view = view;
    }

    /**
     * Loads appointments for a specific month.
     * 
     * @param year the year
     * @param month the month (1-12)
     * @return list of appointments for the month
     */
    public List<Appointment> loadAppointmentsForMonth(int year, int month) {
        LocalDate startOfMonth = LocalDate.of(year, month, 1);
        LocalDate endOfMonth = startOfMonth.plusMonths(1).minusDays(1);
        LocalDateTime startDateTime = startOfMonth.atStartOfDay();
        LocalDateTime endDateTime = endOfMonth.atTime(23, 59, 59);

        return appointmentService.findAppointmentsByDateRange(startDateTime, endDateTime);
    }

    /**
     * Loads appointments for a specific week.
     * 
     * @param startOfWeek the start date of the week
     * @return list of appointments for the week
     */
    public List<Appointment> loadAppointmentsForWeek(LocalDate startOfWeek) {
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        LocalDateTime startDateTime = startOfWeek.atStartOfDay();
        LocalDateTime endDateTime = endOfWeek.atTime(23, 59, 59);

        return appointmentService.findAppointmentsByDateRange(startDateTime, endDateTime);
    }

    /**
     * Loads appointments for a specific date.
     * 
     * @param date the date
     * @return list of appointments for the date
     */
    public List<Appointment> loadAppointmentsForDate(LocalDate date) {
        LocalDateTime startDateTime = date.atStartOfDay();
        LocalDateTime endDateTime = date.atTime(23, 59, 59);

        return appointmentService.findAppointmentsByDateRange(startDateTime, endDateTime);
    }

    /**
     * Filters appointments by vet.
     * 
     * @param appointments the list of appointments to filter
     * @param vetId the vet ID to filter by (null for all vets)
     * @return filtered list of appointments
     */
    public List<Appointment> filterByVet(List<Appointment> appointments, Integer vetId) {
        if (vetId == null) {
            return appointments;
        }
        return appointments.stream()
                .filter(a -> a.getVet().getId().equals(vetId))
                .collect(Collectors.toList());
    }

    /**
     * Filters appointments by status.
     * 
     * @param appointments the list of appointments to filter
     * @param status the status to filter by (null for all statuses)
     * @return filtered list of appointments
     */
    public List<Appointment> filterByStatus(List<Appointment> appointments, AppointmentStatus status) {
        if (status == null) {
            return appointments;
        }
        return appointments.stream()
                .filter(a -> a.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Gets all vets for the filter dropdown.
     * 
     * @return list of all vets
     */
    public List<Vet> getAllVets() {
        return new ArrayList<>(vetRepository.findAll());
    }

    /**
     * Gets an appointment by ID.
     * 
     * @param appointmentId the appointment ID
     * @return the appointment or null if not found
     */
    public Appointment getAppointment(Integer appointmentId) {
        return appointmentService.findById(appointmentId).orElse(null);
    }

    /**
     * Confirms an appointment.
     * 
     * @param appointmentId the appointment ID
     * @return the confirmed appointment
     */
    public Appointment confirmAppointment(Integer appointmentId) {
        return appointmentService.confirmAppointment(appointmentId);
    }

    /**
     * Cancels an appointment.
     * 
     * @param appointmentId the appointment ID
     * @param reason the cancellation reason
     * @return the cancelled appointment
     */
    public Appointment cancelAppointment(Integer appointmentId, String reason) {
        return appointmentService.cancelAppointment(appointmentId, reason);
    }

}
