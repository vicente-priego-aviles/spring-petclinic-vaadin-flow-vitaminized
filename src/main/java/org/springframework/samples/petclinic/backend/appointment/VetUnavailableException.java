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

/**
 * Exception thrown when a veterinarian is not available for an appointment.
 * 
 * <p>This exception is thrown when attempting to schedule an appointment
 * during a time when the veterinarian is unavailable due to vacation,
 * sick leave, or other reasons, or when the requested time is outside
 * the vet's working hours.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentService
 * @see VetUnavailability
 * @see VetSchedule
 */
public class VetUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer vetId;
    private final LocalDateTime requestedDateTime;
    private final String unavailabilityReason;

    /**
     * Constructs a new VetUnavailableException with a detail message.
     * 
     * @param message the detail message
     */
    public VetUnavailableException(String message) {
        super(message);
        this.vetId = null;
        this.requestedDateTime = null;
        this.unavailabilityReason = null;
    }

    /**
     * Constructs a new VetUnavailableException with unavailability details.
     * 
     * @param message the detail message
     * @param vetId the ID of the unavailable veterinarian
     * @param requestedDateTime the requested date/time
     * @param unavailabilityReason the reason for unavailability
     */
    public VetUnavailableException(String message, Integer vetId, LocalDateTime requestedDateTime,
            String unavailabilityReason) {
        super(message);
        this.vetId = vetId;
        this.requestedDateTime = requestedDateTime;
        this.unavailabilityReason = unavailabilityReason;
    }

    /**
     * Returns the ID of the unavailable veterinarian.
     * 
     * @return the vet ID, or null if not specified
     */
    public Integer getVetId() {
        return vetId;
    }

    /**
     * Returns the requested date/time.
     * 
     * @return the requested date/time, or null if not specified
     */
    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    /**
     * Returns the reason for the vet's unavailability.
     * 
     * @return the unavailability reason, or null if not specified
     */
    public String getUnavailabilityReason() {
        return unavailabilityReason;
    }

}
