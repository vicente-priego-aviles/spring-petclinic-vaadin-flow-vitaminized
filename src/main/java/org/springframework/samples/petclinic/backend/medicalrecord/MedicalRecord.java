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
package org.springframework.samples.petclinic.backend.medicalrecord;

import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.samples.petclinic.backend.model.BaseEntity;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.vet.Vet;

/**
 * JPA entity representing a medical record for a pet in the veterinary clinic system.
 * 
 * <p>A medical record captures detailed information about a pet's medical history,
 * including diagnoses, treatments, prescribed medications, and follow-up care.
 * Each record is associated with a specific pet and the veterinarian who created it.</p>
 * 
 * <p>This entity supports the clinic's need to maintain comprehensive medical histories
 * for each pet, enabling veterinarians to make informed decisions about ongoing care
 * and treatment plans.</p>
 * 
 * <h2>Validation Constraints</h2>
 * <ul>
 *   <li>Record date cannot be in the future</li>
 *   <li>Diagnosis is mandatory (max 500 characters)</li>
 *   <li>Treatment is mandatory (max 1000 characters)</li>
 *   <li>Pet and Vet references are mandatory</li>
 *   <li>Follow-up date must be after record date (if provided)</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see Pet
 * @see Vet
 * @see MedicalRecordRepository
 */
@Entity
@Table(name = "medical_records")
public class MedicalRecord extends BaseEntity {

    /**
     * The date when this medical record was created.
     * Cannot be in the future.
     */
    @Column(name = "record_date")
    @NotNull(message = "Record date is required")
    @PastOrPresent(message = "Record date cannot be in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;

    /**
     * The medical diagnosis for the pet.
     * This is a mandatory field describing the identified condition or illness.
     */
    @Column(name = "diagnosis", length = 500)
    @NotBlank(message = "Diagnosis is required")
    @Size(max = 500, message = "Diagnosis cannot exceed 500 characters")
    private String diagnosis;

    /**
     * The treatment administered or prescribed for the pet.
     * This is a mandatory field describing the medical intervention.
     */
    @Column(name = "treatment", length = 1000)
    @NotBlank(message = "Treatment is required")
    @Size(max = 1000, message = "Treatment cannot exceed 1000 characters")
    private String treatment;

    /**
     * Any medication prescribed to the pet.
     * This is an optional field.
     */
    @Column(name = "prescribed_medication", length = 255)
    @Size(max = 255, message = "Prescribed medication cannot exceed 255 characters")
    private String prescribedMedication;

    /**
     * The scheduled follow-up date for the pet.
     * If provided, must be after the record date.
     */
    @Column(name = "follow_up_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate followUpDate;

    /**
     * Additional notes about the pet's condition or treatment.
     * This is an optional field for any extra information.
     */
    @Column(name = "notes", length = 2000)
    @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
    private String notes;

    /**
     * The pet this medical record belongs to.
     * This is a mandatory relationship.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    @NotNull(message = "Pet is required")
    private Pet pet;

    /**
     * The veterinarian who created this medical record.
     * This is a mandatory relationship.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "vet_id", nullable = false)
    @NotNull(message = "Veterinarian is required")
    private Vet vet;

    /**
     * Default constructor initializing the record date to today.
     */
    public MedicalRecord() {
        this.recordDate = LocalDate.now();
    }

    /**
     * Validates that the follow-up date is after the record date.
     * 
     * @return true if follow-up date is null or after record date, false otherwise
     */
    @AssertTrue(message = "Follow-up date must be after record date")
    public boolean isFollowUpDateValid() {
        if (followUpDate == null || recordDate == null) {
            return true;
        }
        return followUpDate.isAfter(recordDate);
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    public String getPrescribedMedication() {
        return prescribedMedication;
    }

    public void setPrescribedMedication(String prescribedMedication) {
        this.prescribedMedication = prescribedMedication;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Vet getVet() {
        return vet;
    }

    public void setVet(Vet vet) {
        this.vet = vet;
    }

}
