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
 * Exception thrown when attempting to schedule an appointment with a veterinarian
 * who is not available at the requested time.
 * <p>
 * This exception is thrown when:
 * <ul>
 *   <li>The requested time is outside the vet's working hours</li>
 *   <li>The vet has a marked unavailability period (vacation, sick leave, etc.)</li>
 *   <li>The requested day is not in the vet's working schedule</li>
 * </ul>
 * </p>
 *
 * <p>Business Context:
 * Veterinarians have defined schedules and may have periods of unavailability.
 * This exception ensures appointments are only scheduled when vets are actually
 * available to provide care.
 * </p>
 *
 * @author Victor Priego
 * @since 3.0.0
 */
public class VetUnavailableException extends RuntimeException {

    private final Integer vetId;
    private final LocalDateTime requestedDateTime;
    private final String unavailabilityReason;

    /**
     * Constructs a new vet unavailable exception with a detail message.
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
     * Constructs a new vet unavailable exception with full details.
     *
     * @param message the detail message
     * @param vetId the ID of the unavailable veterinarian
     * @param requestedDateTime the requested appointment date/time
     * @param unavailabilityReason the specific reason for unavailability
     */
    public VetUnavailableException(String message, Integer vetId,
                                  LocalDateTime requestedDateTime,
                                  String unavailabilityReason) {
        super(message);
        this.vetId = vetId;
        this.requestedDateTime = requestedDateTime;
        this.unavailabilityReason = unavailabilityReason;
    }

    /**
     * Gets the veterinarian ID.
     *
     * @return the vet ID, or null if not available
     */
    public Integer getVetId() {
        return vetId;
    }

    /**
     * Gets the requested appointment date and time.
     *
     * @return the requested date/time, or null if not available
     */
    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    /**
     * Gets the specific reason for the veterinarian's unavailability.
     *
     * @return the unavailability reason, or null if not available
     */
    public String getUnavailabilityReason() {
        return unavailabilityReason;
    }
}

