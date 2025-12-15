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

/**
 * Exception thrown when attempting to access or modify an appointment that does not exist.
 * <p>
 * This exception is typically thrown when:
 * <ul>
 *   <li>Trying to retrieve an appointment by an ID that doesn't exist in the database</li>
 *   <li>Attempting to update or delete an appointment that was already deleted</li>
 *   <li>Referencing an appointment in a business operation when it's not found</li>
 * </ul>
 * </p>
 *
 * <p>Business Context:
 * This is a standard not-found exception for the appointment domain. It helps
 * distinguish between validation errors (invalid data) and missing data errors.
 * </p>
 *
 * @author Victor Priego
 * @since 3.0.0
 */
public class AppointmentNotFoundException extends RuntimeException {

    private final Integer appointmentId;

    /**
     * Constructs a new appointment not found exception with a detail message.
     *
     * @param message the detail message
     */
    public AppointmentNotFoundException(String message) {
        super(message);
        this.appointmentId = null;
    }

    /**
     * Constructs a new appointment not found exception with the appointment ID.
     *
     * @param message the detail message
     * @param appointmentId the ID of the appointment that was not found
     */
    public AppointmentNotFoundException(String message, Integer appointmentId) {
        super(message);
        this.appointmentId = appointmentId;
    }

    /**
     * Constructs a new appointment not found exception for a specific ID.
     *
     * @param appointmentId the ID of the appointment that was not found
     */
    public AppointmentNotFoundException(Integer appointmentId) {
        super("Appointment not found with ID: " + appointmentId);
        this.appointmentId = appointmentId;
    }

    /**
     * Gets the appointment ID that was not found.
     *
     * @return the appointment ID, or null if not available
     */
    public Integer getAppointmentId() {
        return appointmentId;
    }
}

