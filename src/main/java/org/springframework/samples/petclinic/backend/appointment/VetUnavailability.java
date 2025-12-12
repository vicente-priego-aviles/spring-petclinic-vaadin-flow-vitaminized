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
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.samples.petclinic.backend.model.BaseEntity;
import org.springframework.samples.petclinic.backend.vet.Vet;

/**
 * JPA entity representing a period when a veterinarian is unavailable.
 * 
 * <p>This entity tracks planned and unplanned absences such as vacations,
 * sick leave, conferences, and other periods when a vet cannot see patients.
 * The unavailability periods are used to prevent appointment scheduling
 * during these times.</p>
 * 
 * <h2>Business Rules</h2>
 * <ul>
 *   <li>Start date/time must be before end date/time</li>
 *   <li>Unavailability periods can span multiple days</li>
 *   <li>Existing appointments during unavailability should be rescheduled</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see Vet
 * @see UnavailabilityType
 * @see VetUnavailabilityRepository
 */
@Entity
@Table(name = "vet_unavailability")
public class VetUnavailability extends BaseEntity {

    @NotNull(message = "Veterinarian is required")
    @ManyToOne
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @NotNull(message = "Start date and time is required")
    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;

    @NotNull(message = "End date and time is required")
    @Column(name = "end_date_time", nullable = false)
    private LocalDateTime endDateTime;

    @Size(max = 200, message = "Reason cannot exceed 200 characters")
    @Column(name = "reason", length = 200)
    private String reason;

    @NotNull(message = "Unavailability type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "unavailability_type", nullable = false, length = 20)
    private UnavailabilityType unavailabilityType;

    @Column(name = "is_all_day")
    private Boolean isAllDay = false;

    @Column(name = "is_recurring")
    private Boolean isRecurring = false;

    @Column(name = "recurring_pattern", length = 50)
    private String recurringPattern;

    /**
     * Default constructor required by JPA.
     */
    public VetUnavailability() {
        this.isAllDay = false;
        this.isRecurring = false;
    }

    /**
     * Validates that the start date/time is before the end date/time.
     * 
     * @return true if start is before end, false otherwise
     */
    @AssertTrue(message = "Start date/time must be before end date/time")
    public boolean isValidDateTimeRange() {
        if (startDateTime == null || endDateTime == null) {
            return true;
        }
        return startDateTime.isBefore(endDateTime);
    }

    /**
     * Checks if a given date/time falls within this unavailability period.
     * 
     * @param dateTime the date/time to check
     * @return true if the date/time is within the unavailability period
     */
    public boolean coversDateTime(LocalDateTime dateTime) {
        if (dateTime == null || startDateTime == null || endDateTime == null) {
            return false;
        }
        return !dateTime.isBefore(startDateTime) && !dateTime.isAfter(endDateTime);
    }

    /**
     * Checks if this unavailability period overlaps with a given time range.
     * 
     * @param start the start of the time range
     * @param end the end of the time range
     * @return true if there is an overlap, false otherwise
     */
    public boolean overlaps(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || startDateTime == null || endDateTime == null) {
            return false;
        }
        return startDateTime.isBefore(end) && endDateTime.isAfter(start);
    }

    /**
     * Calculates the duration of this unavailability period in hours.
     * 
     * @return the duration in hours
     */
    public long getDurationHours() {
        if (startDateTime == null || endDateTime == null) {
            return 0;
        }
        return java.time.Duration.between(startDateTime, endDateTime).toHours();
    }

    // Getters and Setters

    public Vet getVet() {
        return vet;
    }

    public void setVet(Vet vet) {
        this.vet = vet;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public UnavailabilityType getUnavailabilityType() {
        return unavailabilityType;
    }

    public void setUnavailabilityType(UnavailabilityType unavailabilityType) {
        this.unavailabilityType = unavailabilityType;
    }

    public Boolean getIsAllDay() {
        return isAllDay;
    }

    public void setIsAllDay(Boolean isAllDay) {
        this.isAllDay = isAllDay;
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

}
