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

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for {@link VetUnavailability} entity operations.
 * 
 * <p>Provides CRUD operations and custom queries for managing veterinarian
 * unavailability periods such as vacations, sick leave, and conferences.</p>
 * 
 * @author PetClinic Contributors
 * @see VetUnavailability
 * @see AppointmentService
 */
@Repository
public interface VetUnavailabilityRepository extends JpaRepository<VetUnavailability, Integer> {

    /**
     * Finds all unavailability periods for a specific veterinarian.
     * 
     * @param vetId the ID of the veterinarian
     * @return list of unavailability periods for the vet
     */
    @Query("SELECT vu FROM VetUnavailability vu LEFT JOIN FETCH vu.vet WHERE vu.vet.id = :vetId "
            + "ORDER BY vu.startDateTime DESC")
    List<VetUnavailability> findByVetId(@Param("vetId") Integer vetId);

    /**
     * Finds unavailability periods for a vet within a date range.
     * 
     * @param vetId the ID of the veterinarian
     * @param startDate the start of the date range
     * @param endDate the end of the date range
     * @return list of unavailability periods within the range
     */
    @Query("SELECT vu FROM VetUnavailability vu LEFT JOIN FETCH vu.vet WHERE vu.vet.id = :vetId "
            + "AND vu.startDateTime <= :endDate AND vu.endDateTime >= :startDate "
            + "ORDER BY vu.startDateTime")
    List<VetUnavailability> findByVetIdAndDateRange(@Param("vetId") Integer vetId,
            @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Checks if a vet is unavailable at a specific date/time.
     * 
     * @param vetId the ID of the veterinarian
     * @param dateTime the date/time to check
     * @return list of unavailability periods covering the date/time
     */
    @Query("SELECT vu FROM VetUnavailability vu WHERE vu.vet.id = :vetId "
            + "AND vu.startDateTime <= :dateTime AND vu.endDateTime >= :dateTime")
    List<VetUnavailability> findUnavailabilityAtDateTime(@Param("vetId") Integer vetId,
            @Param("dateTime") LocalDateTime dateTime);

    /**
     * Checks if a vet has any unavailability overlapping with a time range.
     * 
     * @param vetId the ID of the veterinarian
     * @param startTime the start of the time range
     * @param endTime the end of the time range
     * @return true if there is overlapping unavailability
     */
    @Query("SELECT COUNT(vu) > 0 FROM VetUnavailability vu WHERE vu.vet.id = :vetId "
            + "AND vu.startDateTime < :endTime AND vu.endDateTime > :startTime")
    boolean hasOverlappingUnavailability(@Param("vetId") Integer vetId,
            @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * Finds all upcoming unavailability periods for a vet.
     * 
     * @param vetId the ID of the veterinarian
     * @param fromDate the date from which to search
     * @return list of upcoming unavailability periods
     */
    @Query("SELECT vu FROM VetUnavailability vu LEFT JOIN FETCH vu.vet WHERE vu.vet.id = :vetId "
            + "AND vu.endDateTime >= :fromDate ORDER BY vu.startDateTime")
    List<VetUnavailability> findUpcomingByVetId(@Param("vetId") Integer vetId,
            @Param("fromDate") LocalDateTime fromDate);

    /**
     * Finds all unavailability periods of a specific type for a vet.
     * 
     * @param vetId the ID of the veterinarian
     * @param type the unavailability type
     * @return list of unavailability periods of the given type
     */
    @Query("SELECT vu FROM VetUnavailability vu LEFT JOIN FETCH vu.vet WHERE vu.vet.id = :vetId "
            + "AND vu.unavailabilityType = :type ORDER BY vu.startDateTime DESC")
    List<VetUnavailability> findByVetIdAndType(@Param("vetId") Integer vetId,
            @Param("type") UnavailabilityType type);

    /**
     * Finds all current unavailability periods (ongoing right now).
     * 
     * @param currentTime the current date/time
     * @return list of current unavailability periods
     */
    @Query("SELECT vu FROM VetUnavailability vu LEFT JOIN FETCH vu.vet "
            + "WHERE vu.startDateTime <= :currentTime AND vu.endDateTime >= :currentTime")
    List<VetUnavailability> findCurrentUnavailability(@Param("currentTime") LocalDateTime currentTime);

    /**
     * Deletes all unavailability periods for a specific veterinarian.
     * 
     * @param vetId the ID of the veterinarian
     */
    void deleteByVetId(@Param("vetId") Integer vetId);

    /**
     * Finds all unavailability periods within a date range (all vets).
     * 
     * @param startDate the start of the date range
     * @param endDate the end of the date range
     * @return list of unavailability periods within the range
     */
    @Query("SELECT vu FROM VetUnavailability vu LEFT JOIN FETCH vu.vet "
            + "WHERE vu.startDateTime <= :endDate AND vu.endDateTime >= :startDate "
            + "ORDER BY vu.startDateTime")
    List<VetUnavailability> findByDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

}
