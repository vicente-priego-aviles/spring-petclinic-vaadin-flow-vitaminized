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
 * Exception thrown when an appointment scheduling conflict is detected.
 * 
 * <p>This exception is thrown when attempting to schedule an appointment
 * that conflicts with an existing appointment for the same veterinarian.
 * Conflicts occur when appointment time slots overlap.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentService
 */
public class AppointmentConflictException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer conflictingAppointmentId;
    private final LocalDateTime requestedDateTime;
    private final Integer vetId;

    /**
     * Constructs a new AppointmentConflictException with a detail message.
     * 
     * @param message the detail message
     */
    public AppointmentConflictException(String message) {
        super(message);
        this.conflictingAppointmentId = null;
        this.requestedDateTime = null;
        this.vetId = null;
    }

    /**
     * Constructs a new AppointmentConflictException with conflict details.
     * 
     * @param message the detail message
     * @param conflictingAppointmentId the ID of the conflicting appointment
     * @param requestedDateTime the requested date/time that caused the conflict
     * @param vetId the ID of the veterinarian
     */
    public AppointmentConflictException(String message, Integer conflictingAppointmentId,
            LocalDateTime requestedDateTime, Integer vetId) {
        super(message);
        this.conflictingAppointmentId = conflictingAppointmentId;
        this.requestedDateTime = requestedDateTime;
        this.vetId = vetId;
    }

    /**
     * Returns the ID of the conflicting appointment.
     * 
     * @return the conflicting appointment ID, or null if not specified
     */
    public Integer getConflictingAppointmentId() {
        return conflictingAppointmentId;
    }

    /**
     * Returns the requested date/time that caused the conflict.
     * 
     * @return the requested date/time, or null if not specified
     */
    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    /**
     * Returns the ID of the veterinarian involved in the conflict.
     * 
     * @return the vet ID, or null if not specified
     */
    public Integer getVetId() {
        return vetId;
    }

}
