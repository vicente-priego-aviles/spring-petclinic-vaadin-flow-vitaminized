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
package org.springframework.samples.petclinic.backend.appointment;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for {@link VetSchedule} entity operations.
 * 
 * <p>Provides CRUD operations and custom queries for managing veterinarian
 * working schedules, including finding schedules by vet and day of week.</p>
 * 
 * @author PetClinic Contributors
 * @see VetSchedule
 * @see AppointmentService
 */
@Repository
public interface VetScheduleRepository extends JpaRepository<VetSchedule, Integer> {

    /**
     * Finds all schedules for a specific veterinarian.
     * 
     * @param vetId the ID of the veterinarian
     * @return list of schedules for the vet
     */
    @Query("SELECT vs FROM VetSchedule vs LEFT JOIN FETCH vs.vet WHERE vs.vet.id = :vetId "
            + "ORDER BY vs.dayOfWeek")
    List<VetSchedule> findByVetId(@Param("vetId") Integer vetId);

    /**
     * Finds all active schedules for a specific veterinarian.
     * 
     * @param vetId the ID of the veterinarian
     * @return list of active schedules for the vet
     */
    @Query("SELECT vs FROM VetSchedule vs LEFT JOIN FETCH vs.vet WHERE vs.vet.id = :vetId "
            + "AND vs.isActive = true ORDER BY vs.dayOfWeek")
    List<VetSchedule> findActiveByVetId(@Param("vetId") Integer vetId);

    /**
     * Finds the schedule for a specific vet on a specific day of week.
     * 
     * @param vetId the ID of the veterinarian
     * @param dayOfWeek the day of week
     * @return the schedule if found
     */
    @Query("SELECT vs FROM VetSchedule vs LEFT JOIN FETCH vs.vet WHERE vs.vet.id = :vetId "
            + "AND vs.dayOfWeek = :dayOfWeek")
    Optional<VetSchedule> findByVetIdAndDayOfWeek(@Param("vetId") Integer vetId,
            @Param("dayOfWeek") DayOfWeek dayOfWeek);

    /**
     * Finds the active schedule for a specific vet on a specific day of week.
     * 
     * @param vetId the ID of the veterinarian
     * @param dayOfWeek the day of week
     * @return the active schedule if found
     */
    @Query("SELECT vs FROM VetSchedule vs LEFT JOIN FETCH vs.vet WHERE vs.vet.id = :vetId "
            + "AND vs.dayOfWeek = :dayOfWeek AND vs.isActive = true")
    Optional<VetSchedule> findActiveByVetIdAndDayOfWeek(@Param("vetId") Integer vetId,
            @Param("dayOfWeek") DayOfWeek dayOfWeek);

    /**
     * Finds all vets who work on a specific day of week.
     * 
     * @param dayOfWeek the day of week
     * @return list of schedules for vets working on that day
     */
    @Query("SELECT vs FROM VetSchedule vs LEFT JOIN FETCH vs.vet WHERE vs.dayOfWeek = :dayOfWeek "
            + "AND vs.isActive = true ORDER BY vs.startTime")
    List<VetSchedule> findByDayOfWeek(@Param("dayOfWeek") DayOfWeek dayOfWeek);

    /**
     * Checks if a vet has any active schedules.
     * 
     * @param vetId the ID of the veterinarian
     * @return true if the vet has active schedules
     */
    @Query("SELECT COUNT(vs) > 0 FROM VetSchedule vs WHERE vs.vet.id = :vetId AND vs.isActive = true")
    boolean hasActiveSchedule(@Param("vetId") Integer vetId);

    /**
     * Deletes all schedules for a specific veterinarian.
     * 
     * @param vetId the ID of the veterinarian
     */
    void deleteByVetId(@Param("vetId") Integer vetId);

    /**
     * Finds all schedules with their vets loaded.
     * 
     * @return list of all schedules
     */
    @Query("SELECT vs FROM VetSchedule vs LEFT JOIN FETCH vs.vet ORDER BY vs.vet.lastName, vs.dayOfWeek")
    List<VetSchedule> findAllWithVet();

}
