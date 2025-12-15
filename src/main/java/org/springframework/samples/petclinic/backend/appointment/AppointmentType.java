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
 * Enumeration representing the different types of veterinary appointments.
 * 
 * <p>Each appointment type has an associated default duration and may require
 * specific veterinary specialties. The type determines the nature of the visit
 * and helps in scheduling appropriate time slots.</p>
 * 
 * @author PetClinic Contributors
 * @see Appointment
 */
public enum AppointmentType {

    /**
     * Routine health checkup for general wellness assessment.
     * Default duration: 30 minutes.
     */
    CHECKUP("Checkup", 30, false),

    /**
     * Vaccination appointment for administering vaccines.
     * Default duration: 15 minutes.
     */
    VACCINATION("Vaccination", 15, false),

    /**
     * Surgical procedure requiring specialized care.
     * Default duration: 120 minutes.
     * Requires surgery specialty.
     */
    SURGERY("Surgery", 120, true),

    /**
     * Emergency appointment for urgent medical situations.
     * Default duration: 45 minutes.
     * Can override scheduling constraints.
     */
    EMERGENCY("Emergency", 45, false),

    /**
     * General consultation for discussing pet health concerns.
     * Default duration: 30 minutes.
     */
    CONSULTATION("Consultation", 30, false),

    /**
     * Follow-up appointment after a previous visit or procedure.
     * Default duration: 20 minutes.
     */
    FOLLOW_UP("Follow-up", 20, false),

    /**
     * Dental examination and treatment.
     * Default duration: 45 minutes.
     * Requires dentistry specialty.
     */
    DENTAL("Dental", 45, true),

    /**
     * Grooming services appointment.
     * Default duration: 60 minutes.
     */
    GROOMING("Grooming", 60, false);

    private final String displayName;
    private final int defaultDurationMinutes;
    private final boolean requiresSpecialty;

    AppointmentType(String displayName, int defaultDurationMinutes, boolean requiresSpecialty) {
        this.displayName = displayName;
        this.defaultDurationMinutes = defaultDurationMinutes;
        this.requiresSpecialty = requiresSpecialty;
    }

    /**
     * Returns the human-readable display name for this appointment type.
     * 
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the default duration in minutes for this appointment type.
     * 
     * @return the default duration in minutes
     */
    public int getDefaultDurationMinutes() {
        return defaultDurationMinutes;
    }

    /**
     * Indicates whether this appointment type requires a veterinarian
     * with a specific specialty.
     * 
     * @return true if a specialty is required, false otherwise
     */
    public boolean isRequiresSpecialty() {
        return requiresSpecialty;
    }

}
