package org.springframework.samples.petclinic.backend.appointment;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.samples.petclinic.backend.vet.Vet;

public interface AppointmentVetRepository extends JpaRepository<Vet, Long> {

    Optional<Vet> findById(Long id);
}
