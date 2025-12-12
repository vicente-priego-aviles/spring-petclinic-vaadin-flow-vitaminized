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

import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Data repository for {@link MedicalRecord} domain objects providing data access
 * operations for the veterinary clinic's medical records management system.
 * 
 * <p>This repository serves as the data access layer for medical records in the PetClinic
 * application. It provides operations for retrieving, saving, and counting medical records
 * associated with pets and veterinarians.</p>
 * 
 * <p>The interface extends Spring Data's base {@link Repository} interface to explicitly
 * declare only the methods needed by the application, following the interface segregation
 * principle.</p>
 * 
 * <h2>Query Methods</h2>
 * <ul>
 *   <li>Find all records by pet ID (ordered by date descending)</li>
 *   <li>Find all records by vet ID</li>
 *   <li>Count records by pet ID</li>
 * </ul>
 * 
 * <h2>Transaction Management</h2>
 * <p>All read operations are marked with {@code @Transactional(readOnly = true)} to optimize
 * database performance.</p>
 * 
 * @author PetClinic Contributors
 * @see MedicalRecord
 * @see org.springframework.data.repository.Repository
 */
public interface MedicalRecordRepository extends Repository<MedicalRecord, Integer> {

    /**
     * Retrieves all medical records for a specific pet, ordered by record date descending.
     * 
     * <p>This method is used to display the complete medical history of a pet,
     * with the most recent records appearing first.</p>
     * 
     * @param petId the unique identifier of the pet
     * @return a list of medical records for the pet, ordered by record date descending;
     *         returns an empty list if no records are found
     */
    @Query("SELECT mr FROM MedicalRecord mr WHERE mr.pet.id = :petId ORDER BY mr.recordDate DESC")
    @Transactional(readOnly = true)
    List<MedicalRecord> findByPetIdOrderByRecordDateDesc(@Param("petId") Integer petId);

    /**
     * Retrieves all medical records created by a specific veterinarian.
     * 
     * <p>This method is useful for generating reports on a veterinarian's
     * patient history and workload.</p>
     * 
     * @param vetId the unique identifier of the veterinarian
     * @return a list of medical records created by the veterinarian;
     *         returns an empty list if no records are found
     */
    @Query("SELECT mr FROM MedicalRecord mr WHERE mr.vet.id = :vetId")
    @Transactional(readOnly = true)
    List<MedicalRecord> findByVetId(@Param("vetId") Integer vetId);

    /**
     * Counts the total number of medical records for a specific pet.
     * 
     * <p>This method is useful for displaying summary statistics about
     * a pet's medical history.</p>
     * 
     * @param petId the unique identifier of the pet
     * @return the total number of medical records for the pet
     */
    @Query("SELECT COUNT(mr) FROM MedicalRecord mr WHERE mr.pet.id = :petId")
    @Transactional(readOnly = true)
    int countByPetId(@Param("petId") Integer petId);

    /**
     * Retrieves a medical record by its unique identifier.
     * 
     * @param id the unique identifier of the medical record
     * @return the medical record if found, or {@code null} if not found
     */
    @Query("SELECT mr FROM MedicalRecord mr WHERE mr.id = :id")
    @Transactional(readOnly = true)
    MedicalRecord findById(@Param("id") Integer id);

    /**
     * Persists a medical record to the database, either inserting a new record
     * or updating an existing one.
     * 
     * @param medicalRecord the medical record entity to save; must not be {@code null}
     * @throws DataAccessException if there is an error accessing the database
     */
    void save(MedicalRecord medicalRecord) throws DataAccessException;

}
