package org.springframework.samples.petclinic.backend.appointment;

public class OwnerNotFoundException extends RuntimeException {
    
    public OwnerNotFoundException(String message) {
        super(message);
    }
    
    public OwnerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
