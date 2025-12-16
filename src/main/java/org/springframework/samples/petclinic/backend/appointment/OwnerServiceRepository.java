package org.springframework.samples.petclinic.backend.appointment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.samples.petclinic.backend.owner.Owner;

public interface OwnerServiceRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findById(Long id);

    List<Owner> findByLastNameContainingIgnoreCase(String lastName);

    boolean existsById(Long id);
}
