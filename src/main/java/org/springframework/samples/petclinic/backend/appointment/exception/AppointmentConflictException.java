/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.backend.appointment.exception;

import java.time.LocalDateTime;

/**
 * Exception thrown when attempting to schedule an appointment that conflicts with
 * an existing appointment.
 * <p>
 * This exception is thrown when:
 * <ul>
 *   <li>A vet already has an appointment at the requested time</li>
 *   <li>There is insufficient buffer time between consecutive appointments</li>
 *   <li>The appointment would exceed the vet's maximum daily appointment limit</li>
 * </ul>
 * </p>
 *
 * <p>Business Context:
 * Double-booking prevention is critical for clinic operations. This exception helps
 * maintain data integrity and ensures that scheduling conflicts are properly handled
 * at the service layer before database persistence.
 * </p>
 *
 * @author Victor Priego
 * @since 3.0.0
 */
public class AppointmentConflictException extends RuntimeException {

    private final Integer vetId;
    private final LocalDateTime requestedDateTime;
    private final Integer conflictingAppointmentId;

    /**
     * Constructs a new appointment conflict exception with a detail message.
     *
     * @param message the detail message
     */
    public AppointmentConflictException(String message) {
        super(message);
        this.vetId = null;
        this.requestedDateTime = null;
        this.conflictingAppointmentId = null;
    }

    /**
     * Constructs a new appointment conflict exception with full details.
     *
     * @param message the detail message
     * @param vetId the ID of the veterinarian
     * @param requestedDateTime the requested appointment date/time
     * @param conflictingAppointmentId the ID of the conflicting appointment
     */
    public AppointmentConflictException(String message, Integer vetId,
                                       LocalDateTime requestedDateTime,
                                       Integer conflictingAppointmentId) {
        super(message);
        this.vetId = vetId;
        this.requestedDateTime = requestedDateTime;
        this.conflictingAppointmentId = conflictingAppointmentId;
    }

    /**
     * Gets the veterinarian ID involved in the conflict.
     *
     * @return the vet ID, or null if not available
     */
    public Integer getVetId() {
        return vetId;
    }

    /**
     * Gets the requested appointment date and time that caused the conflict.
     *
     * @return the requested date/time, or null if not available
     */
    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    /**
     * Gets the ID of the appointment that conflicts with the requested time.
     *
     * @return the conflicting appointment ID, or null if not available
     */
    public Integer getConflictingAppointmentId() {
        return conflictingAppointmentId;
    }
}

