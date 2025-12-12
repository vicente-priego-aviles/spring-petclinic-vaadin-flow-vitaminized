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
package org.springframework.samples.petclinic.backend.appointment;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.samples.petclinic.backend.model.BaseEntity;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.vet.Vet;

/**
 * JPA entity representing a veterinary appointment in the clinic scheduling system.
 * 
 * <p>An appointment represents a scheduled visit between a pet and a veterinarian.
 * It tracks the appointment details including date/time, type, status, and any
 * notes from both the owner and the veterinarian.</p>
 * 
 * <h2>Business Rules</h2>
 * <ul>
 *   <li>Appointments must be at least 2 hours in the future</li>
 *   <li>Cannot schedule more than 3 months in advance</li>
 *   <li>Duration must be 15, 30, 45, 60, 90, or 120 minutes</li>
 *   <li>Emergency appointments can override some constraints</li>
 *   <li>Cancelled appointments cannot be confirmed again</li>
 *   <li>Completed appointments cannot be modified</li>
 * </ul>
 * 
 * <h2>Concurrency Control</h2>
 * <p>This entity uses optimistic locking via the {@code version} field to prevent
 * concurrent modifications and handle race conditions in double-booking scenarios.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentType
 * @see AppointmentStatus
 * @see AppointmentRepository
 * @see AppointmentService
 */
@Entity
@Table(name = "appointments")
public class Appointment extends BaseEntity {

    @NotNull(message = "Pet is required")
    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @NotNull(message = "Veterinarian is required")
    @ManyToOne
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @NotNull(message = "Appointment date and time is required")
    @Column(name = "appointment_date_time", nullable = false)
    private LocalDateTime appointmentDateTime;

    @NotNull(message = "Duration is required")
    @Min(value = 15, message = "Minimum duration is 15 minutes")
    @Max(value = 120, message = "Maximum duration is 120 minutes")
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 30;

    @NotNull(message = "Appointment type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "appointment_type", nullable = false, length = 20)
    private AppointmentType appointmentType;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    @NotNull(message = "Reason for visit is required")
    @Size(min = 1, max = 500, message = "Reason must be between 1 and 500 characters")
    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Size(max = 1000, message = "Owner notes cannot exceed 1000 characters")
    @Column(name = "owner_notes", length = 1000)
    private String ownerNotes;

    @Size(max = 1000, message = "Vet notes cannot exceed 1000 characters")
    @Column(name = "vet_notes", length = 1000)
    private String vetNotes;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "last_modified_date", nullable = false)
    private LocalDateTime lastModifiedDate;

    @Size(max = 200, message = "Cancellation reason cannot exceed 200 characters")
    @Column(name = "cancellation_reason", length = 200)
    private String cancellationReason;

    @Column(name = "is_recurring")
    private Boolean isRecurring = false;

    @Column(name = "recurring_pattern", length = 50)
    private String recurringPattern;

    @Column(name = "parent_appointment_id")
    private Integer parentAppointmentId;

    @Column(name = "reminder_sent")
    private Boolean reminderSent = false;

    @Column(name = "confirmation_sent")
    private Boolean confirmationSent = false;

    @Version
    @Column(name = "version")
    private Long version;

    /**
     * Default constructor required by JPA.
     * Initializes the appointment with default values.
     */
    public Appointment() {
        this.status = AppointmentStatus.SCHEDULED;
        this.durationMinutes = 30;
        this.isRecurring = false;
        this.reminderSent = false;
        this.confirmationSent = false;
    }

    /**
     * Sets the created and last modified dates before persisting.
     */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("UTC"));
        this.createdDate = now;
        this.lastModifiedDate = now;
    }

    /**
     * Updates the last modified date before updating.
     */
    @PreUpdate
    protected void onUpdate() {
        this.lastModifiedDate = LocalDateTime.now(ZoneId.of("UTC"));
    }

    /**
     * Calculates the end time of the appointment based on start time and duration.
     * 
     * @return the end date/time of the appointment
     */
    public LocalDateTime getEndDateTime() {
        if (appointmentDateTime == null || durationMinutes == null) {
            return null;
        }
        return appointmentDateTime.plusMinutes(durationMinutes);
    }

    /**
     * Checks if this appointment conflicts with another appointment.
     * Two appointments conflict if they overlap in time for the same vet.
     * 
     * @param other the other appointment to check against
     * @return true if there is a conflict, false otherwise
     */
    public boolean conflictsWith(Appointment other) {
        if (other == null || !this.vet.getId().equals(other.getVet().getId())) {
            return false;
        }
        LocalDateTime thisStart = this.appointmentDateTime;
        LocalDateTime thisEnd = this.getEndDateTime();
        LocalDateTime otherStart = other.getAppointmentDateTime();
        LocalDateTime otherEnd = other.getEndDateTime();

        return thisStart.isBefore(otherEnd) && thisEnd.isAfter(otherStart);
    }

    /**
     * Checks if this appointment can be modified based on its current status.
     * 
     * @return true if the appointment can be modified, false otherwise
     */
    public boolean canBeModified() {
        return status != null && !status.isTerminal();
    }

    /**
     * Checks if this appointment can be cancelled.
     * 
     * @return true if the appointment can be cancelled, false otherwise
     */
    public boolean canBeCancelled() {
        return status != null && status.canCancel();
    }

    /**
     * Checks if this appointment can be rescheduled.
     * 
     * @return true if the appointment can be rescheduled, false otherwise
     */
    public boolean canBeRescheduled() {
        return status != null && status.canReschedule();
    }

    /**
     * Converts the appointment date/time to a specific timezone.
     * 
     * @param zoneId the target timezone
     * @return the appointment date/time in the specified timezone
     */
    public ZonedDateTime getAppointmentDateTimeInZone(ZoneId zoneId) {
        if (appointmentDateTime == null) {
            return null;
        }
        return appointmentDateTime.atZone(ZoneId.of("UTC")).withZoneSameInstant(zoneId);
    }

    // Getters and Setters

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Vet getVet() {
        return vet;
    }

    public void setVet(Vet vet) {
        this.vet = vet;
    }

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = appointmentDateTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public AppointmentType getAppointmentType() {
        return appointmentType;
    }

    public void setAppointmentType(AppointmentType appointmentType) {
        this.appointmentType = appointmentType;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getOwnerNotes() {
        return ownerNotes;
    }

    public void setOwnerNotes(String ownerNotes) {
        this.ownerNotes = ownerNotes;
    }

    public String getVetNotes() {
        return vetNotes;
    }

    public void setVetNotes(String vetNotes) {
        this.vetNotes = vetNotes;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public LocalDateTime getLastModifiedDate() {
        return lastModifiedDate;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public Boolean getIsRecurring() {
        return isRecurring;
    }

    public void setIsRecurring(Boolean isRecurring) {
        this.isRecurring = isRecurring;
    }

    public String getRecurringPattern() {
        return recurringPattern;
    }

    public void setRecurringPattern(String recurringPattern) {
        this.recurringPattern = recurringPattern;
    }

    public Integer getParentAppointmentId() {
        return parentAppointmentId;
    }

    public void setParentAppointmentId(Integer parentAppointmentId) {
        this.parentAppointmentId = parentAppointmentId;
    }

    public Boolean getReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(Boolean reminderSent) {
        this.reminderSent = reminderSent;
    }

    public Boolean getConfirmationSent() {
        return confirmationSent;
    }

    public void setConfirmationSent(Boolean confirmationSent) {
        this.confirmationSent = confirmationSent;
    }

    public Long getVersion() {
        return version;
    }

}
