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

/**
 * Enumeration representing the lifecycle status of an appointment.
 * 
 * <p>Appointments progress through various states from initial scheduling
 * to completion or cancellation. The status determines what actions can
 * be performed on an appointment.</p>
 * 
 * <h2>Status Transitions</h2>
 * <ul>
 *   <li>SCHEDULED → CONFIRMED, CANCELLED</li>
 *   <li>CONFIRMED → COMPLETED, CANCELLED, NO_SHOW</li>
 *   <li>CANCELLED → (terminal state)</li>
 *   <li>COMPLETED → (terminal state)</li>
 *   <li>NO_SHOW → (terminal state)</li>
 *   <li>WAITLISTED → SCHEDULED, CANCELLED</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see Appointment
 */
public enum AppointmentStatus {

    /**
     * Initial status when an appointment is first created.
     * The appointment is booked but not yet confirmed.
     */
    SCHEDULED("Scheduled", "#3498db", true, true),

    /**
     * The appointment has been confirmed by the clinic or owner.
     * Ready for the scheduled visit.
     */
    CONFIRMED("Confirmed", "#27ae60", true, true),

    /**
     * The appointment has been cancelled.
     * This is a terminal state - cancelled appointments cannot be reactivated.
     */
    CANCELLED("Cancelled", "#e74c3c", false, false),

    /**
     * The appointment has been completed successfully.
     * This is a terminal state - completed appointments cannot be modified.
     */
    COMPLETED("Completed", "#9b59b6", false, false),

    /**
     * The owner/pet did not show up for the appointment.
     * This is a terminal state for tracking purposes.
     */
    NO_SHOW("No Show", "#f39c12", false, false),

    /**
     * The appointment is on a waitlist due to no available slots.
     * Will be automatically scheduled when a slot becomes available.
     */
    WAITLISTED("Waitlisted", "#95a5a6", true, true),

    /**
     * The appointment is currently in progress.
     * Transitioned from CONFIRMED when the visit begins.
     */
    IN_PROGRESS("In Progress", "#1abc9c", false, true);

    private final String displayName;
    private final String colorCode;
    private final boolean canReschedule;
    private final boolean canCancel;

    AppointmentStatus(String displayName, String colorCode, boolean canReschedule, boolean canCancel) {
        this.displayName = displayName;
        this.colorCode = colorCode;
        this.canReschedule = canReschedule;
        this.canCancel = canCancel;
    }

    /**
     * Returns the human-readable display name for this status.
     * 
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the color code (hex) for visual representation in the UI.
     * 
     * @return the hex color code
     */
    public String getColorCode() {
        return colorCode;
    }

    /**
     * Indicates whether an appointment with this status can be rescheduled.
     * 
     * @return true if rescheduling is allowed, false otherwise
     */
    public boolean canReschedule() {
        return canReschedule;
    }

    /**
     * Indicates whether an appointment with this status can be cancelled.
     * 
     * @return true if cancellation is allowed, false otherwise
     */
    public boolean canCancel() {
        return canCancel;
    }

    /**
     * Checks if this status represents a terminal state.
     * Terminal states cannot transition to other states.
     * 
     * @return true if this is a terminal state, false otherwise
     */
    public boolean isTerminal() {
        return this == CANCELLED || this == COMPLETED || this == NO_SHOW;
    }

    /**
     * Checks if this status represents an active appointment.
     * Active appointments are those that are expected to occur.
     * 
     * @return true if the appointment is active, false otherwise
     */
    public boolean isActive() {
        return this == SCHEDULED || this == CONFIRMED || this == IN_PROGRESS;
    }

}
