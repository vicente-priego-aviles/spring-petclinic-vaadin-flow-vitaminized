package org.springframework.samples.petclinic.backend.appointment;

public class InvalidAppointmentException extends RuntimeException {
    
    public InvalidAppointmentException(String message) {
        super(message);
    }
    
    public InvalidAppointmentException(String message, Throwable cause) {
        super(message, cause);
    }
}
