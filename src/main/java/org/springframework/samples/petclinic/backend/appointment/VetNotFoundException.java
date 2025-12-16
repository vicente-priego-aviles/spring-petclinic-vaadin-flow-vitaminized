package org.springframework.samples.petclinic.backend.appointment;

public class VetNotFoundException extends RuntimeException {
    
    public VetNotFoundException(String message) {
        super(message);
    }
    
    public VetNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
