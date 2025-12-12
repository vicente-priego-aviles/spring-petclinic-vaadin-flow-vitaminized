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

import java.util.Collection;
import java.util.List;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import org.springframework.samples.petclinic.backend.medicalrecord.MedicalRecord;
import org.springframework.samples.petclinic.backend.medicalrecord.MedicalRecordRepository;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.OwnerRepository;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.owner.PetRepository;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.backend.vet.VetRepository;

/**
 * Presenter component for the medical record form view, implementing the MVP pattern.
 * 
 * <p>This presenter handles the business logic for creating and editing medical records,
 * including loading pet and veterinarian data, validating input, and persisting records.</p>
 * 
 * <p>The presenter is scoped to the route, meaning a new instance is created for each
 * navigation to the form route and destroyed when navigating away.</p>
 * 
 * @author PetClinic Contributors
 * @see MedicalRecordFormView
 * @see MedicalRecordRepository
 */
@SpringComponent
@RouteScope
public class MedicalRecordFormPresenter {

    private final MedicalRecordRepository medicalRecordRepository;
    private final OwnerRepository ownerRepository;
    private final PetRepository petRepository;
    private final VetRepository vetRepository;

    private MedicalRecordFormView view;
    private Owner owner;
    private Pet pet;
    private MedicalRecord medicalRecord;

    /**
     * Constructs a new MedicalRecordFormPresenter with the required repository dependencies.
     * 
     * @param medicalRecordRepository repository for accessing medical record data
     * @param ownerRepository repository for accessing owner data
     * @param petRepository repository for accessing pet data
     * @param vetRepository repository for accessing veterinarian data
     */
    MedicalRecordFormPresenter(MedicalRecordRepository medicalRecordRepository,
            OwnerRepository ownerRepository,
            PetRepository petRepository,
            VetRepository vetRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.ownerRepository = ownerRepository;
        this.petRepository = petRepository;
        this.vetRepository = vetRepository;
    }

    /**
     * Associates this presenter with its view.
     * 
     * @param view the MedicalRecordFormView instance to associate with this presenter
     */
    public void setView(MedicalRecordFormView view) {
        this.view = view;
    }

    /**
     * Initializes the presenter for creating a new medical record.
     * 
     * <p>Loads the owner and pet information, creates a new medical record instance,
     * and populates the view with available veterinarians.</p>
     * 
     * @param ownerId the unique identifier of the pet's owner
     * @param petId the unique identifier of the pet
     */
    public void initNew(Integer ownerId, Integer petId) {
        this.owner = ownerRepository.findById(ownerId);
        this.pet = petRepository.findById(petId);
        this.medicalRecord = new MedicalRecord();
        this.medicalRecord.setPet(pet);

        Collection<Vet> vets = vetRepository.findAll();
        List<MedicalRecord> previousRecords = medicalRecordRepository.findByPetIdOrderByRecordDateDesc(petId);

        view.show(owner, pet, medicalRecord, vets, previousRecords);
    }

    /**
     * Initializes the presenter for editing an existing medical record.
     * 
     * <p>Loads the owner, pet, and existing medical record information,
     * and populates the view with available veterinarians.</p>
     * 
     * @param ownerId the unique identifier of the pet's owner
     * @param petId the unique identifier of the pet
     * @param recordId the unique identifier of the medical record to edit
     */
    public void initEdit(Integer ownerId, Integer petId, Integer recordId) {
        this.owner = ownerRepository.findById(ownerId);
        this.pet = petRepository.findById(petId);
        this.medicalRecord = medicalRecordRepository.findById(recordId);

        Collection<Vet> vets = vetRepository.findAll();
        List<MedicalRecord> previousRecords = medicalRecordRepository.findByPetIdOrderByRecordDateDesc(petId);

        view.show(owner, pet, medicalRecord, vets, previousRecords);
    }

    /**
     * Saves the medical record to the database.
     * 
     * <p>Persists the medical record and navigates back to the medical records list.</p>
     */
    public void save() {
        medicalRecordRepository.save(medicalRecord);
        view.navigateToMedicalRecords(owner.getId(), pet.getId());
    }

    /**
     * Returns the current medical record being edited.
     * 
     * @return the medical record instance
     */
    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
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
