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
package org.springframework.samples.petclinic.ui.view.medicalrecord;

import java.util.List;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import org.springframework.samples.petclinic.backend.medicalrecord.MedicalRecord;
import org.springframework.samples.petclinic.backend.medicalrecord.MedicalRecordRepository;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.OwnerRepository;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.owner.PetRepository;

/**
 * Presenter component for the medical records list view, implementing the MVP pattern.
 * 
 * <p>This presenter acts as the intermediary between the {@link MedicalRecordsView} (UI layer)
 * and the data repositories, handling all business logic related to displaying and managing
 * medical records for a specific pet.</p>
 * 
 * <p>The presenter is scoped to the route, meaning a new instance is created for each
 * navigation to the medical records route and destroyed when navigating away.</p>
 * 
 * @author PetClinic Contributors
 * @see MedicalRecordsView
 * @see MedicalRecordRepository
 */
@SpringComponent
@RouteScope
public class MedicalRecordsPresenter {

    private final MedicalRecordRepository medicalRecordRepository;
    private final OwnerRepository ownerRepository;
    private final PetRepository petRepository;

    private MedicalRecordsView view;
    private Owner owner;
    private Pet pet;

    /**
     * Constructs a new MedicalRecordsPresenter with the required repository dependencies.
     * 
     * @param medicalRecordRepository repository for accessing medical record data
     * @param ownerRepository repository for accessing owner data
     * @param petRepository repository for accessing pet data
     */
    MedicalRecordsPresenter(MedicalRecordRepository medicalRecordRepository,
            OwnerRepository ownerRepository,
            PetRepository petRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.ownerRepository = ownerRepository;
        this.petRepository = petRepository;
    }

    /**
     * Associates this presenter with its view.
     * 
     * @param view the MedicalRecordsView instance to associate with this presenter
     */
    public void setView(MedicalRecordsView view) {
        this.view = view;
    }

    /**
     * Initializes the presenter with the owner and pet context.
     * 
     * <p>Loads the owner and pet information, then retrieves all medical records
     * for the pet ordered by record date descending.</p>
     * 
     * @param ownerId the unique identifier of the pet's owner
     * @param petId the unique identifier of the pet
     */
    public void init(Integer ownerId, Integer petId) {
        this.owner = ownerRepository.findById(ownerId);
        this.pet = petRepository.findById(petId);

        List<MedicalRecord> records = medicalRecordRepository.findByPetIdOrderByRecordDateDesc(petId);
        int recordCount = medicalRecordRepository.countByPetId(petId);

        view.show(owner, pet, records, recordCount);
    }

    /**
     * Returns the current owner.
     * 
     * @return the owner associated with the current context
     */
    public Owner getOwner() {
        return owner;
    }

    /**
     * Returns the current pet.
     * 
     * @return the pet associated with the current context
     */
    public Pet getPet() {
        return pet;
    }

}
