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
 * Enumeration representing the reasons for a veterinarian's unavailability.
 * 
 * <p>This enum is used to categorize periods when a vet is not available
 * for appointments, such as vacations, sick leave, or conferences.</p>
 * 
 * @author PetClinic Contributors
 * @see VetUnavailability
 */
public enum UnavailabilityType {

    /**
     * Planned vacation or holiday time off.
     */
    VACATION("Vacation", "#3498db"),

    /**
     * Sick leave due to illness.
     */
    SICK_LEAVE("Sick Leave", "#e74c3c"),

    /**
     * Personal time off for non-medical reasons.
     */
    PERSONAL("Personal", "#9b59b6"),

    /**
     * Attending a professional conference or training.
     */
    CONFERENCE("Conference", "#27ae60"),

    /**
     * Maternity or paternity leave.
     */
    PARENTAL_LEAVE("Parental Leave", "#f39c12"),

    /**
     * Administrative duties or meetings.
     */
    ADMINISTRATIVE("Administrative", "#95a5a6"),

    /**
     * Emergency or unplanned absence.
     */
    EMERGENCY("Emergency", "#e67e22"),

    /**
     * Other reasons not covered by specific categories.
     */
    OTHER("Other", "#7f8c8d");

    private final String displayName;
    private final String colorCode;

    UnavailabilityType(String displayName, String colorCode) {
        this.displayName = displayName;
        this.colorCode = colorCode;
    }

    /**
     * Returns the human-readable display name for this unavailability type.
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

}
