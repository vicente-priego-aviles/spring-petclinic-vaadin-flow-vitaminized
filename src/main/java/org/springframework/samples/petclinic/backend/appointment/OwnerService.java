package org.springframework.samples.petclinic.backend.appointment;

import java.util.List;
import java.util.Optional;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OwnerService {

    private final OwnerServiceRepository ownerRepository;

    public OwnerService(OwnerServiceRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    public Owner createOwner(Owner owner) {
        return ownerRepository.save(owner);
    }

    public Owner getOwner(Long id) {
        return ownerRepository.findById(id)
            .orElseThrow(() -> new OwnerNotFoundException("Owner not found with id: " + id));
    }

    public Owner updateOwner(Long id, Owner updatedOwner) {
        Owner existingOwner = ownerRepository.findById(id)
            .orElseThrow(() -> new OwnerNotFoundException("Owner not found with id: " + id));

        existingOwner.setFirstName(updatedOwner.getFirstName());
        existingOwner.setLastName(updatedOwner.getLastName());
        existingOwner.setAddress(updatedOwner.getAddress());
        existingOwner.setCity(updatedOwner.getCity());
        existingOwner.setTelephone(updatedOwner.getTelephone());

        return ownerRepository.save(existingOwner);
    }

    public void deleteOwner(Long id) {
        Owner owner = ownerRepository.findById(id)
            .orElseThrow(() -> new OwnerNotFoundException("Owner not found with id: " + id));
        ownerRepository.delete(owner);
    }

    public List<Owner> searchOwners(String lastName) {
        return ownerRepository.findByLastNameContainingIgnoreCase(lastName);
    }

    public Owner addPetToOwner(Long ownerId, Pet pet) {
        Owner owner = ownerRepository.findById(ownerId)
            .orElseThrow(() -> new OwnerNotFoundException("Owner not found with id: " + ownerId));

        owner.addPet(pet);
        return ownerRepository.save(owner);
    }

    public List<Owner> getAllOwners() {
        return ownerRepository.findAll();
    }

    public boolean existsById(Long id) {
        return ownerRepository.existsById(id);
    }
}
