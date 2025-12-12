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
 * Exception thrown when an appointment cannot be found.
 * 
 * <p>This exception is thrown when attempting to retrieve, update, or
 * cancel an appointment that does not exist in the system.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentService
 */
public class AppointmentNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer appointmentId;

    /**
     * Constructs a new AppointmentNotFoundException with a detail message.
     * 
     * @param message the detail message
     */
    public AppointmentNotFoundException(String message) {
        super(message);
        this.appointmentId = null;
    }

    /**
     * Constructs a new AppointmentNotFoundException with the appointment ID.
     * 
     * @param message the detail message
     * @param appointmentId the ID of the appointment that was not found
     */
    public AppointmentNotFoundException(String message, Integer appointmentId) {
        super(message);
        this.appointmentId = appointmentId;
    }

    /**
     * Returns the ID of the appointment that was not found.
     * 
     * @return the appointment ID, or null if not specified
     */
    public Integer getAppointmentId() {
        return appointmentId;
    }

}
