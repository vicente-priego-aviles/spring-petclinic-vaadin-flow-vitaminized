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

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.AppointmentService;
import org.springframework.samples.petclinic.backend.appointment.UnavailabilityType;
import org.springframework.samples.petclinic.backend.appointment.VetSchedule;
import org.springframework.samples.petclinic.backend.appointment.VetUnavailability;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.backend.vet.VetRepository;
import org.springframework.stereotype.Component;
import com.vaadin.flow.spring.annotation.UIScope;

/**
 * Presenter for the Vet Schedule Management view following the MVP pattern.
 * 
 * <p>Handles business logic for managing veterinarian working schedules
 * and unavailability periods.</p>
 * 
 * @author PetClinic Contributors
 * @see VetScheduleManagementView
 * @see AppointmentService
 */
@Component
@UIScope
public class VetScheduleManagementPresenter {

    private final AppointmentService appointmentService;
    private final VetRepository vetRepository;
    private VetScheduleManagementView view;

    @Autowired
    public VetScheduleManagementPresenter(AppointmentService appointmentService, VetRepository vetRepository) {
        this.appointmentService = appointmentService;
        this.vetRepository = vetRepository;
    }

    /**
     * Sets the view for this presenter.
     * 
     * @param view the schedule management view
     */
    public void setView(VetScheduleManagementView view) {
        this.view = view;
    }

    /**
     * Gets all vets.
     * 
     * @return list of all vets
     */
    public List<Vet> getAllVets() {
        return new ArrayList<>(vetRepository.findAll());
    }

    /**
     * Gets a vet by ID.
     * 
     * @param vetId the vet ID
     * @return the vet or null if not found
     */
    public Vet getVet(Integer vetId) {
        return vetRepository.findAll().stream()
                .filter(v -> v.getId().equals(vetId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets schedules for a vet.
     * 
     * @param vetId the vet ID
     * @return list of schedules
     */
    public List<VetSchedule> getSchedulesForVet(Integer vetId) {
        return appointmentService.findSchedulesByVet(vetId);
    }

    /**
     * Gets unavailability periods for a vet.
     * 
     * @param vetId the vet ID
     * @return list of unavailability periods
     */
    public List<VetUnavailability> getUnavailabilityForVet(Integer vetId) {
        return appointmentService.findUnavailabilityByVet(vetId);
    }

    /**
     * Gets upcoming appointments for a vet.
     * 
     * @param vetId the vet ID
     * @return list of upcoming appointments
     */
    public List<Appointment> getUpcomingAppointments(Integer vetId) {
        return appointmentService.findAppointmentsByVet(vetId);
    }

    /**
     * Saves a vet schedule.
     * 
     * @param vet the vet
     * @param dayOfWeek the day of week
     * @param startTime the start time
     * @param endTime the end time
     * @param breakStartTime optional break start time
     * @param breakEndTime optional break end time
     * @param maxAppointments max appointments per day
     * @param isActive whether the schedule is active
     * @return the saved schedule
     */
    public VetSchedule saveSchedule(Vet vet, DayOfWeek dayOfWeek, LocalTime startTime,
            LocalTime endTime, LocalTime breakStartTime, LocalTime breakEndTime,
            Integer maxAppointments, boolean isActive) {
        VetSchedule schedule = new VetSchedule();
        schedule.setVet(vet);
        schedule.setDayOfWeek(dayOfWeek);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        schedule.setBreakStartTime(breakStartTime);
        schedule.setBreakEndTime(breakEndTime);
        schedule.setMaxAppointmentsPerDay(maxAppointments);
        schedule.setIsActive(isActive);

        return appointmentService.saveVetSchedule(schedule);
    }

    /**
     * Updates an existing schedule.
     * 
     * @param schedule the schedule to update
     * @return the updated schedule
     */
    public VetSchedule updateSchedule(VetSchedule schedule) {
        return appointmentService.saveVetSchedule(schedule);
    }

    /**
     * Saves a vet unavailability period.
     * 
     * @param vet the vet
     * @param startDateTime the start date/time
     * @param endDateTime the end date/time
     * @param reason the reason
     * @param type the unavailability type
     * @param isAllDay whether it's all day
     * @return the saved unavailability
     */
    public VetUnavailability saveUnavailability(Vet vet, LocalDateTime startDateTime,
            LocalDateTime endDateTime, String reason, UnavailabilityType type, boolean isAllDay) {
        VetUnavailability unavailability = new VetUnavailability();
        unavailability.setVet(vet);
        unavailability.setStartDateTime(startDateTime);
        unavailability.setEndDateTime(endDateTime);
        unavailability.setReason(reason);
        unavailability.setUnavailabilityType(type);
        unavailability.setIsAllDay(isAllDay);

        return appointmentService.saveVetUnavailability(unavailability);
    }

    /**
     * Deletes an unavailability period.
     * 
     * @param unavailabilityId the unavailability ID
     */
    public void deleteUnavailability(Integer unavailabilityId) {
        appointmentService.deleteUnavailability(unavailabilityId);
    }

}
