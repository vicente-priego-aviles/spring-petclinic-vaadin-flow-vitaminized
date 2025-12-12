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
 * Exception thrown when an appointment time is invalid.
 * 
 * <p>This exception is thrown when the requested appointment time violates
 * business rules such as:</p>
 * <ul>
 *   <li>Appointment is less than 2 hours in the future</li>
 *   <li>Appointment is more than 3 months in advance</li>
 *   <li>Appointment is outside business hours</li>
 *   <li>Invalid duration specified</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see AppointmentService
 */
public class InvalidAppointmentTimeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final LocalDateTime requestedDateTime;
    private final String validationRule;

    /**
     * Constructs a new InvalidAppointmentTimeException with a detail message.
     * 
     * @param message the detail message
     */
    public InvalidAppointmentTimeException(String message) {
        super(message);
        this.requestedDateTime = null;
        this.validationRule = null;
    }

    /**
     * Constructs a new InvalidAppointmentTimeException with validation details.
     * 
     * @param message the detail message
     * @param requestedDateTime the invalid date/time
     * @param validationRule the validation rule that was violated
     */
    public InvalidAppointmentTimeException(String message, LocalDateTime requestedDateTime,
            String validationRule) {
        super(message);
        this.requestedDateTime = requestedDateTime;
        this.validationRule = validationRule;
    }

    /**
     * Returns the requested date/time that was invalid.
     * 
     * @return the requested date/time, or null if not specified
     */
    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    /**
     * Returns the validation rule that was violated.
     * 
     * @return the validation rule, or null if not specified
     */
    public String getValidationRule() {
        return validationRule;
    }

}
