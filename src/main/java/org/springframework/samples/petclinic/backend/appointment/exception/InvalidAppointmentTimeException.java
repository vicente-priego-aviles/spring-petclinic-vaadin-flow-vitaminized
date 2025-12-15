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
 * Exception thrown when attempting to schedule an appointment at an invalid time.
 * <p>
 * This exception is thrown when appointment scheduling violates time-related business rules:
 * <ul>
 *   <li>Appointment is in the past</li>
 *   <li>Appointment is too close to the current time (less than 2 hours away)</li>
 *   <li>Appointment is too far in the future (more than 3 months away)</li>
 *   <li>Appointment duration is not one of the allowed values</li>
 *   <li>Appointment is outside business hours</li>
 *   <li>Appointment is on a weekend or holiday when clinic is closed</li>
 * </ul>
 * </p>
 *
 * <p>Business Context:
 * The clinic has specific policies about when appointments can be scheduled. These policies
 * help manage operations efficiently, prevent last-minute bookings that can't be accommodated,
 * and ensure appointments are scheduled within a reasonable planning horizon.
 * </p>
 *
 * @author Victor Priego
 * @since 3.0.0
 */
public class InvalidAppointmentTimeException extends RuntimeException {

    private final LocalDateTime requestedDateTime;
    private final String violatedRule;

    /**
     * Constructs a new invalid appointment time exception with a detail message.
     *
     * @param message the detail message
     */
    public InvalidAppointmentTimeException(String message) {
        super(message);
        this.requestedDateTime = null;
        this.violatedRule = null;
    }

    /**
     * Constructs a new invalid appointment time exception with full details.
     *
     * @param message the detail message
     * @param requestedDateTime the invalid requested date/time
     * @param violatedRule description of which business rule was violated
     */
    public InvalidAppointmentTimeException(String message, LocalDateTime requestedDateTime,
                                          String violatedRule) {
        super(message);
        this.requestedDateTime = requestedDateTime;
        this.violatedRule = violatedRule;
    }

    /**
     * Gets the requested appointment date and time that was invalid.
     *
     * @return the requested date/time, or null if not available
     */
    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    /**
     * Gets a description of which business rule was violated.
     *
     * @return the violated rule description, or null if not available
     */
    public String getViolatedRule() {
        return violatedRule;
    }
}

