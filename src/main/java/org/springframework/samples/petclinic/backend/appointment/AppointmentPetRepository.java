package org.springframework.samples.petclinic.backend.appointment;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.samples.petclinic.backend.owner.Pet;

public interface AppointmentPetRepository extends JpaRepository<Pet, Long> {

    Optional<Pet> findById(Long id);
}
