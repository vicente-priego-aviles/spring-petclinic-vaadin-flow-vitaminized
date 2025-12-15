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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.AppointmentService;
import org.springframework.samples.petclinic.backend.appointment.AppointmentStatus;
import org.springframework.samples.petclinic.backend.appointment.AppointmentType;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.backend.vet.VetRepository;
import org.springframework.stereotype.Component;
import com.vaadin.flow.spring.annotation.UIScope;

/**
 * Presenter for the Appointment Management view following the MVP pattern.
 * 
 * <p>Handles business logic for managing appointments including listing,
 * filtering, confirming, cancelling, completing, and bulk operations.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentManagementView
 * @see AppointmentService
 */
@Component
@UIScope
public class AppointmentManagementPresenter {

    private final AppointmentService appointmentService;
    private final VetRepository vetRepository;
    private AppointmentManagementView view;

    @Autowired
    public AppointmentManagementPresenter(AppointmentService appointmentService, VetRepository vetRepository) {
        this.appointmentService = appointmentService;
        this.vetRepository = vetRepository;
    }

    /**
     * Sets the view for this presenter.
     * 
     * @param view the management view
     */
    public void setView(AppointmentManagementView view) {
        this.view = view;
    }

    /**
     * Loads all appointments.
     * 
     * @return list of all appointments
     */
    public List<Appointment> loadAllAppointments() {
        return appointmentService.findAllAppointments();
    }

    /**
     * Filters appointments by multiple criteria.
     * 
     * @param appointments the list to filter
     * @param vetId filter by vet (null for all)
     * @param status filter by status (null for all)
     * @param type filter by type (null for all)
     * @param searchText search in pet name, owner name, or reason
     * @return filtered list
     */
    public List<Appointment> filterAppointments(List<Appointment> appointments, Integer vetId,
            AppointmentStatus status, AppointmentType type, String searchText) {
        return appointments.stream()
                .filter(a -> vetId == null || a.getVet().getId().equals(vetId))
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> type == null || a.getAppointmentType() == type)
                .filter(a -> {
                    if (searchText == null || searchText.isEmpty()) {
                        return true;
                    }
                    String search = searchText.toLowerCase();
                    return a.getPet().getName().toLowerCase().contains(search)
                            || a.getPet().getOwner().getLastName().toLowerCase().contains(search)
                            || a.getPet().getOwner().getFirstName().toLowerCase().contains(search)
                            || (a.getReason() != null && a.getReason().toLowerCase().contains(search));
                })
                .collect(Collectors.toList());
    }

    /**
     * Gets all vets for filtering.
     * 
     * @return list of all vets
     */
    public List<Vet> getAllVets() {
        return new ArrayList<>(vetRepository.findAll());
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

    /**
     * Completes an appointment.
     * 
     * @param appointmentId the appointment ID
     * @param vetNotes optional vet notes
     * @return the completed appointment
     */
    public Appointment completeAppointment(Integer appointmentId, String vetNotes) {
        return appointmentService.completeAppointment(appointmentId, vetNotes);
    }

    /**
     * Marks an appointment as no-show.
     * 
     * @param appointmentId the appointment ID
     * @return the updated appointment
     */
    public Appointment markAsNoShow(Integer appointmentId) {
        return appointmentService.markAsNoShow(appointmentId);
    }

    /**
     * Reschedules an appointment.
     * 
     * @param appointmentId the appointment ID
     * @param newDateTime the new date/time
     * @return the rescheduled appointment
     */
    public Appointment rescheduleAppointment(Integer appointmentId, LocalDateTime newDateTime) {
        return appointmentService.rescheduleAppointment(appointmentId, newDateTime);
    }

    /**
     * Bulk confirms multiple appointments.
     * 
     * @param appointmentIds list of appointment IDs
     * @return number of successfully confirmed appointments
     */
    public int bulkConfirm(List<Integer> appointmentIds) {
        int count = 0;
        for (Integer id : appointmentIds) {
            try {
                appointmentService.confirmAppointment(id);
                count++;
            } catch (Exception e) {
                // Log and continue with next
            }
        }
        return count;
    }

    /**
     * Bulk cancels multiple appointments.
     * 
     * @param appointmentIds list of appointment IDs
     * @param reason the cancellation reason
     * @return number of successfully cancelled appointments
     */
    public int bulkCancel(List<Integer> appointmentIds, String reason) {
        int count = 0;
        for (Integer id : appointmentIds) {
            try {
                appointmentService.cancelAppointment(id, reason);
                count++;
            } catch (Exception e) {
                // Log and continue with next
            }
        }
        return count;
    }

    /**
     * Gets appointment statistics by type.
     * 
     * @return list of type counts
     */
    public List<Object[]> getStatsByType() {
        return appointmentService.getAppointmentStatsByType();
    }

    /**
     * Gets appointment statistics per vet.
     * 
     * @return list of vet appointment counts
     */
    public List<Object[]> getStatsPerVet() {
        return appointmentService.getAppointmentStatsPerVet();
    }

    /**
     * Processes appointment reminders (batch job).
     * 
     * @return number of reminders sent
     */
    public int processReminders() {
        return appointmentService.processAppointmentReminders();
    }

}
