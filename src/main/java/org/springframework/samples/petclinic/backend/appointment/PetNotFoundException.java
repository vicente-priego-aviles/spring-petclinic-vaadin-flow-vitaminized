package org.springframework.samples.petclinic.backend.appointment;

public class PetNotFoundException extends RuntimeException {
    
    public PetNotFoundException(String message) {
        super(message);
    }
    
    public PetNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
