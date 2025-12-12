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
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;

/**
 * Repository interface for {@link Appointment} entity operations.
 * 
 * <p>Provides CRUD operations and custom queries for appointment management,
 * including finding appointments by various criteria, checking for conflicts,
 * and generating statistics.</p>
 * 
 * <h2>Concurrency Control</h2>
 * <p>Some methods use pessimistic locking to prevent race conditions when
 * checking for conflicting appointments during booking.</p>
 * 
 * @author PetClinic Contributors
 * @see Appointment
 * @see AppointmentService
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    /**
     * Finds all appointments for a specific pet, ordered by date descending.
     * Uses LEFT JOIN FETCH to avoid N+1 query problems.
     * 
     * @param petId the ID of the pet
     * @return list of appointments for the pet
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet "
            + "WHERE a.pet.id = :petId ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findByPetIdOrderByAppointmentDateTimeDesc(@Param("petId") Integer petId);

    /**
     * Finds all appointments for a specific veterinarian, ordered by date descending.
     * Uses LEFT JOIN FETCH to avoid N+1 query problems.
     * 
     * @param vetId the ID of the veterinarian
     * @return list of appointments for the vet
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet p "
            + "LEFT JOIN FETCH p.owner WHERE a.vet.id = :vetId ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findByVetIdOrderByAppointmentDateTimeDesc(@Param("vetId") Integer vetId);

    /**
     * Finds all appointments within a date range.
     * 
     * @param startDate the start of the date range
     * @param endDate the end of the date range
     * @return list of appointments within the range
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet p "
            + "LEFT JOIN FETCH p.owner WHERE a.appointmentDateTime >= :startDate "
            + "AND a.appointmentDateTime <= :endDate ORDER BY a.appointmentDateTime")
    List<Appointment> findByDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Finds all appointments with a specific status.
     * 
     * @param status the appointment status
     * @return list of appointments with the given status
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet p "
            + "LEFT JOIN FETCH p.owner WHERE a.status = :status ORDER BY a.appointmentDateTime")
    List<Appointment> findByStatus(@Param("status") AppointmentStatus status);

    /**
     * Finds all appointments for a vet within a date range.
     * 
     * @param vetId the ID of the veterinarian
     * @param startDate the start of the date range
     * @param endDate the end of the date range
     * @return list of appointments for the vet within the range
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet p "
            + "LEFT JOIN FETCH p.owner WHERE a.vet.id = :vetId "
            + "AND a.appointmentDateTime >= :startDate AND a.appointmentDateTime <= :endDate "
            + "ORDER BY a.appointmentDateTime")
    List<Appointment> findByVetIdAndDateRange(@Param("vetId") Integer vetId,
            @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Finds conflicting appointments for a vet at a specific time.
     * Uses pessimistic write lock to prevent race conditions during booking.
     * 
     * <p>Note: This query finds appointments that overlap with the proposed time slot.
     * An appointment conflicts if it starts before the proposed end time and
     * the proposed start time is before the existing appointment's end time.</p>
     * 
     * @param vetId the ID of the veterinarian
     * @param startTime the start time of the proposed appointment
     * @param endTime the end time of the proposed appointment
     * @param excludeId optional appointment ID to exclude (for rescheduling)
     * @return list of conflicting appointments
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointment a WHERE a.vet.id = :vetId "
            + "AND a.status IN (org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.SCHEDULED, "
            + "org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.CONFIRMED) "
            + "AND a.appointmentDateTime < :endTime "
            + "AND (:excludeId IS NULL OR a.id != :excludeId)")
    List<Appointment> findConflictingAppointmentsWithLock(@Param("vetId") Integer vetId,
            @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime,
            @Param("excludeId") Integer excludeId);

    /**
     * Finds conflicting appointments for a vet at a specific time (without lock).
     * 
     * @param vetId the ID of the veterinarian
     * @param startTime the start time of the proposed appointment
     * @param endTime the end time of the proposed appointment
     * @return list of conflicting appointments
     */
    @Query("SELECT a FROM Appointment a WHERE a.vet.id = :vetId "
            + "AND a.status IN (org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.SCHEDULED, "
            + "org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.CONFIRMED) "
            + "AND a.appointmentDateTime < :endTime")
    List<Appointment> findConflictingAppointments(@Param("vetId") Integer vetId,
            @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * Counts active appointments for a vet on a specific date.
     * 
     * @param vetId the ID of the veterinarian
     * @param startOfDay the start of the day
     * @param endOfDay the end of the day
     * @return the count of active appointments
     */
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.vet.id = :vetId "
            + "AND a.status IN (org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.SCHEDULED, "
            + "org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.CONFIRMED) "
            + "AND a.appointmentDateTime >= :startOfDay AND a.appointmentDateTime < :endOfDay")
    long countActiveAppointmentsForVetOnDate(@Param("vetId") Integer vetId,
            @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    /**
     * Finds appointments that need reminders (24 hours before).
     * 
     * @param reminderTime the time threshold for reminders
     * @param endTime the end time threshold
     * @return list of appointments needing reminders
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet p "
            + "LEFT JOIN FETCH p.owner WHERE a.reminderSent = false "
            + "AND a.status IN (org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.SCHEDULED, "
            + "org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.CONFIRMED) "
            + "AND a.appointmentDateTime >= :reminderTime AND a.appointmentDateTime <= :endTime")
    List<Appointment> findAppointmentsNeedingReminders(@Param("reminderTime") LocalDateTime reminderTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * Finds waitlisted appointments for a specific vet.
     * 
     * @param vetId the ID of the veterinarian
     * @return list of waitlisted appointments
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet p "
            + "LEFT JOIN FETCH p.owner WHERE a.vet.id = :vetId "
            + "AND a.status = org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.WAITLISTED "
            + "ORDER BY a.createdDate")
    List<Appointment> findWaitlistedAppointmentsByVet(@Param("vetId") Integer vetId);

    /**
     * Finds all waitlisted appointments ordered by creation date.
     * 
     * @return list of waitlisted appointments
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet p "
            + "LEFT JOIN FETCH p.owner WHERE a.status = org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.WAITLISTED "
            + "ORDER BY a.createdDate")
    List<Appointment> findAllWaitlistedAppointments();

    /**
     * Counts appointments by type for statistics.
     * 
     * @return list of Object arrays with [AppointmentType, count]
     */
    @Query("SELECT a.appointmentType, COUNT(a) FROM Appointment a GROUP BY a.appointmentType")
    List<Object[]> countByAppointmentType();

    /**
     * Counts appointments per vet for statistics.
     * 
     * @return list of Object arrays with [vetId, vetFirstName, vetLastName, count]
     */
    @Query("SELECT a.vet.id, a.vet.firstName, a.vet.lastName, COUNT(a) FROM Appointment a "
            + "GROUP BY a.vet.id, a.vet.firstName, a.vet.lastName ORDER BY COUNT(a) DESC")
    List<Object[]> countAppointmentsPerVet();

    /**
     * Finds recurring appointments by parent appointment ID.
     * 
     * @param parentId the ID of the parent appointment
     * @return list of recurring appointments
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet LEFT JOIN FETCH a.pet "
            + "WHERE a.parentAppointmentId = :parentId ORDER BY a.appointmentDateTime")
    List<Appointment> findByParentAppointmentId(@Param("parentId") Integer parentId);

    /**
     * Finds an appointment by ID with pessimistic lock for updates.
     * 
     * @param id the appointment ID
     * @return the appointment if found
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointment a WHERE a.id = :id")
    Optional<Appointment> findByIdWithLock(@Param("id") Integer id);

    /**
     * Finds all appointments for a pet with a specific status.
     * 
     * @param petId the ID of the pet
     * @param status the appointment status
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet WHERE a.pet.id = :petId "
            + "AND a.status = :status ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findByPetIdAndStatus(@Param("petId") Integer petId,
            @Param("status") AppointmentStatus status);

    /**
     * Finds upcoming appointments for a pet (scheduled or confirmed).
     * 
     * @param petId the ID of the pet
     * @param fromDate the date from which to search
     * @return list of upcoming appointments
     */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.vet WHERE a.pet.id = :petId "
            + "AND a.status IN (org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.SCHEDULED, "
            + "org.springframework.samples.petclinic.backend.appointment.AppointmentStatus.CONFIRMED) "
            + "AND a.appointmentDateTime >= :fromDate ORDER BY a.appointmentDateTime")
    List<Appointment> findUpcomingAppointmentsByPet(@Param("petId") Integer petId,
            @Param("fromDate") LocalDateTime fromDate);

}
