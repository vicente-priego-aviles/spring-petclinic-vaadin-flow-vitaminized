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

import java.time.DayOfWeek;
import java.time.LocalTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.samples.petclinic.backend.model.BaseEntity;
import org.springframework.samples.petclinic.backend.vet.Vet;

/**
 * JPA entity representing a veterinarian's regular working schedule.
 * 
 * <p>Each VetSchedule entry defines the working hours for a specific day of the week.
 * A vet can have multiple schedule entries, one for each working day. The schedule
 * is used to determine available time slots for appointment booking.</p>
 * 
 * <h2>Business Rules</h2>
 * <ul>
 *   <li>Start time must be before end time</li>
 *   <li>A vet can have at most one schedule entry per day of week</li>
 *   <li>Inactive schedules are not considered for availability</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see Vet
 * @see VetScheduleRepository
 */
@Entity
@Table(name = "vet_schedules", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"vet_id", "day_of_week"})
})
public class VetSchedule extends BaseEntity {

    @NotNull(message = "Veterinarian is required")
    @ManyToOne
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @NotNull(message = "Day of week is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private DayOfWeek dayOfWeek;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "break_start_time")
    private LocalTime breakStartTime;

    @Column(name = "break_end_time")
    private LocalTime breakEndTime;

    @Column(name = "max_appointments_per_day")
    private Integer maxAppointmentsPerDay = 8;

    /**
     * Default constructor required by JPA.
     */
    public VetSchedule() {
        this.isActive = true;
        this.maxAppointmentsPerDay = 8;
    }

    /**
     * Validates that the start time is before the end time.
     * 
     * @return true if start time is before end time, false otherwise
     */
    @AssertTrue(message = "Start time must be before end time")
    public boolean isValidTimeRange() {
        if (startTime == null || endTime == null) {
            return true;
        }
        return startTime.isBefore(endTime);
    }

    /**
     * Validates that the break time range is valid if specified.
     * 
     * @return true if break times are valid, false otherwise
     */
    @AssertTrue(message = "Break start time must be before break end time")
    public boolean isValidBreakTimeRange() {
        if (breakStartTime == null || breakEndTime == null) {
            return true;
        }
        return breakStartTime.isBefore(breakEndTime);
    }

    /**
     * Checks if a given time falls within the working hours of this schedule.
     * 
     * @param time the time to check
     * @return true if the time is within working hours, false otherwise
     */
    public boolean isWithinWorkingHours(LocalTime time) {
        if (time == null || startTime == null || endTime == null || !isActive) {
            return false;
        }
        boolean withinMainHours = !time.isBefore(startTime) && !time.isAfter(endTime);
        if (!withinMainHours) {
            return false;
        }
        if (breakStartTime != null && breakEndTime != null) {
            boolean duringBreak = !time.isBefore(breakStartTime) && !time.isAfter(breakEndTime);
            return !duringBreak;
        }
        return true;
    }

    /**
     * Calculates the total working minutes for this schedule entry.
     * 
     * @return the total working minutes excluding break time
     */
    public int getTotalWorkingMinutes() {
        if (startTime == null || endTime == null) {
            return 0;
        }
        int totalMinutes = (endTime.getHour() * 60 + endTime.getMinute()) 
                - (startTime.getHour() * 60 + startTime.getMinute());
        if (breakStartTime != null && breakEndTime != null) {
            int breakMinutes = (breakEndTime.getHour() * 60 + breakEndTime.getMinute())
                    - (breakStartTime.getHour() * 60 + breakStartTime.getMinute());
            totalMinutes -= breakMinutes;
        }
        return totalMinutes;
    }

    // Getters and Setters

    public Vet getVet() {
        return vet;
    }

    public void setVet(Vet vet) {
        this.vet = vet;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalTime getBreakStartTime() {
        return breakStartTime;
    }

    public void setBreakStartTime(LocalTime breakStartTime) {
        this.breakStartTime = breakStartTime;
    }

    public LocalTime getBreakEndTime() {
        return breakEndTime;
    }

    public void setBreakEndTime(LocalTime breakEndTime) {
        this.breakEndTime = breakEndTime;
    }

    public Integer getMaxAppointmentsPerDay() {
        return maxAppointmentsPerDay;
    }

    public void setMaxAppointmentsPerDay(Integer maxAppointmentsPerDay) {
        this.maxAppointmentsPerDay = maxAppointmentsPerDay;
    }

}
