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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.backend.vet.VetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for managing veterinary appointments.
 * 
 * <p>This service provides comprehensive business logic for scheduling, rescheduling,
 * cancelling, and managing appointments. It handles complex scenarios including:</p>
 * <ul>
 *   <li>Scheduling validation (availability, conflicts, business hours)</li>
 *   <li>Race condition handling with pessimistic locking</li>
 *   <li>Recurring appointment creation</li>
 *   <li>Waitlist management</li>
 *   <li>Notification simulation (email/SMS)</li>
 *   <li>Timezone handling (UTC storage, user timezone display)</li>
 * </ul>
 * 
 * <h2>Transaction Management</h2>
 * <p>Critical operations use SERIALIZABLE isolation level to prevent race conditions
 * in double-booking scenarios.</p>
 * 
 * @author PetClinic Contributors
 * @see Appointment
 * @see AppointmentRepository
 * @see AppointmentProperties
 */
@Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final VetScheduleRepository vetScheduleRepository;
    private final VetUnavailabilityRepository vetUnavailabilityRepository;
    private final VetRepository vetRepository;
    private final AppointmentProperties properties;

    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository,
            VetScheduleRepository vetScheduleRepository,
            VetUnavailabilityRepository vetUnavailabilityRepository,
            VetRepository vetRepository,
            AppointmentProperties properties) {
        this.appointmentRepository = appointmentRepository;
        this.vetScheduleRepository = vetScheduleRepository;
        this.vetUnavailabilityRepository = vetUnavailabilityRepository;
        this.vetRepository = vetRepository;
        this.properties = properties;
    }

    /**
     * Schedules a new appointment with full validation.
     * Uses SERIALIZABLE isolation to prevent race conditions.
     * 
     * @param appointment the appointment to schedule
     * @return the scheduled appointment
     * @throws InvalidAppointmentTimeException if the time is invalid
     * @throws VetUnavailableException if the vet is not available
     * @throws AppointmentConflictException if there is a scheduling conflict
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Appointment scheduleAppointment(Appointment appointment) {
        validateAppointmentTime(appointment);
        validateVetAvailability(appointment);
        checkForConflicts(appointment, null);
        checkDailyAppointmentLimit(appointment);

        appointment.setStatus(AppointmentStatus.SCHEDULED);
        Appointment saved = appointmentRepository.save(appointment);

        simulateSendConfirmationEmail(saved);
        logger.info("Appointment scheduled: ID={}, Pet={}, Vet={}, DateTime={}",
                saved.getId(), saved.getPet().getName(), saved.getVet().getLastName(),
                saved.getAppointmentDateTime());

        return saved;
    }

    /**
     * Schedules an appointment or adds to waitlist if no slots available.
     * 
     * @param appointment the appointment to schedule
     * @param addToWaitlistIfUnavailable whether to add to waitlist if unavailable
     * @return the scheduled or waitlisted appointment
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Appointment scheduleOrWaitlist(Appointment appointment, boolean addToWaitlistIfUnavailable) {
        try {
            return scheduleAppointment(appointment);
        } catch (AppointmentConflictException | VetUnavailableException e) {
            if (addToWaitlistIfUnavailable && properties.isEnableWaitlist()) {
                return addToWaitlist(appointment);
            }
            throw e;
        }
    }

    /**
     * Adds an appointment to the waitlist.
     * 
     * @param appointment the appointment to waitlist
     * @return the waitlisted appointment
     */
    @Transactional
    public Appointment addToWaitlist(Appointment appointment) {
        List<Appointment> currentWaitlist = appointmentRepository
                .findWaitlistedAppointmentsByVet(appointment.getVet().getId());
        if (currentWaitlist.size() >= properties.getMaxWaitlistSize()) {
            throw new AppointmentConflictException("Waitlist is full for this veterinarian");
        }

        appointment.setStatus(AppointmentStatus.WAITLISTED);
        Appointment saved = appointmentRepository.save(appointment);

        logger.info("Appointment added to waitlist: ID={}, Pet={}, Vet={}",
                saved.getId(), saved.getPet().getName(), saved.getVet().getLastName());

        return saved;
    }

    /**
     * Reschedules an existing appointment to a new date/time.
     * 
     * @param appointmentId the ID of the appointment to reschedule
     * @param newDateTime the new date/time
     * @return the rescheduled appointment
     * @throws AppointmentNotFoundException if the appointment is not found
     * @throws InvalidAppointmentTimeException if the new time is invalid
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Appointment rescheduleAppointment(Integer appointmentId, LocalDateTime newDateTime) {
        Appointment appointment = appointmentRepository.findByIdWithLock(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + appointmentId, appointmentId));

        if (!appointment.canBeRescheduled()) {
            throw new InvalidAppointmentTimeException(
                    "Appointment cannot be rescheduled in its current status: " + appointment.getStatus());
        }

        LocalDateTime oldDateTime = appointment.getAppointmentDateTime();
        appointment.setAppointmentDateTime(newDateTime);

        validateAppointmentTime(appointment);
        validateVetAvailability(appointment);
        checkForConflicts(appointment, appointmentId);

        Appointment saved = appointmentRepository.save(appointment);

        logger.info("Appointment rescheduled: ID={}, OldDateTime={}, NewDateTime={}",
                appointmentId, oldDateTime, newDateTime);

        return saved;
    }

    /**
     * Cancels an appointment with a reason.
     * 
     * @param appointmentId the ID of the appointment to cancel
     * @param reason the cancellation reason
     * @return the cancelled appointment
     * @throws AppointmentNotFoundException if the appointment is not found
     */
    @Transactional
    public Appointment cancelAppointment(Integer appointmentId, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + appointmentId, appointmentId));

        if (!appointment.canBeCancelled()) {
            throw new InvalidAppointmentTimeException(
                    "Appointment cannot be cancelled in its current status: " + appointment.getStatus());
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(reason);
        Appointment saved = appointmentRepository.save(appointment);

        processWaitlistAfterCancellation(appointment.getVet().getId(), appointment.getAppointmentDateTime());

        logger.info("Appointment cancelled: ID={}, Reason={}", appointmentId, reason);

        return saved;
    }

    /**
     * Confirms an appointment.
     * 
     * @param appointmentId the ID of the appointment to confirm
     * @return the confirmed appointment
     */
    @Transactional
    public Appointment confirmAppointment(Integer appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + appointmentId, appointmentId));

        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new InvalidAppointmentTimeException(
                    "Only scheduled appointments can be confirmed. Current status: " + appointment.getStatus());
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setConfirmationSent(true);
        Appointment saved = appointmentRepository.save(appointment);

        logger.info("Appointment confirmed: ID={}", appointmentId);

        return saved;
    }

    /**
     * Marks an appointment as completed.
     * 
     * @param appointmentId the ID of the appointment to complete
     * @param vetNotes optional notes from the vet
     * @return the completed appointment
     */
    @Transactional
    public Appointment completeAppointment(Integer appointmentId, String vetNotes) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + appointmentId, appointmentId));

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED
                && appointment.getStatus() != AppointmentStatus.IN_PROGRESS) {
            throw new InvalidAppointmentTimeException(
                    "Only confirmed or in-progress appointments can be completed. Current status: "
                            + appointment.getStatus());
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        if (vetNotes != null && !vetNotes.isEmpty()) {
            appointment.setVetNotes(vetNotes);
        }
        Appointment saved = appointmentRepository.save(appointment);

        logger.info("Appointment completed: ID={}", appointmentId);

        return saved;
    }

    /**
     * Marks an appointment as no-show.
     * 
     * @param appointmentId the ID of the appointment
     * @return the updated appointment
     */
    @Transactional
    public Appointment markAsNoShow(Integer appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + appointmentId, appointmentId));

        appointment.setStatus(AppointmentStatus.NO_SHOW);
        Appointment saved = appointmentRepository.save(appointment);

        logger.info("Appointment marked as no-show: ID={}", appointmentId);

        return saved;
    }

    /**
     * Creates recurring appointments for a specified number of weeks.
     * 
     * @param baseAppointment the base appointment to repeat
     * @param weeks the number of weeks to repeat
     * @return list of created appointments
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public List<Appointment> createRecurringAppointments(Appointment baseAppointment, int weeks) {
        if (weeks < 1 || weeks > properties.getMaxRecurringWeeks()) {
            throw new InvalidAppointmentTimeException(
                    "Recurring weeks must be between 1 and " + properties.getMaxRecurringWeeks());
        }

        List<Appointment> appointments = new ArrayList<>();
        Appointment firstAppointment = scheduleAppointment(baseAppointment);
        firstAppointment.setIsRecurring(true);
        firstAppointment.setRecurringPattern("WEEKLY:" + weeks);
        appointmentRepository.save(firstAppointment);
        appointments.add(firstAppointment);

        for (int i = 1; i < weeks; i++) {
            Appointment recurring = new Appointment();
            recurring.setPet(baseAppointment.getPet());
            recurring.setVet(baseAppointment.getVet());
            recurring.setAppointmentDateTime(baseAppointment.getAppointmentDateTime().plusWeeks(i));
            recurring.setDurationMinutes(baseAppointment.getDurationMinutes());
            recurring.setAppointmentType(baseAppointment.getAppointmentType());
            recurring.setReason(baseAppointment.getReason());
            recurring.setOwnerNotes(baseAppointment.getOwnerNotes());
            recurring.setIsRecurring(true);
            recurring.setRecurringPattern("WEEKLY:" + weeks);
            recurring.setParentAppointmentId(firstAppointment.getId());

            try {
                Appointment saved = scheduleAppointment(recurring);
                appointments.add(saved);
            } catch (AppointmentConflictException | VetUnavailableException e) {
                logger.warn("Could not schedule recurring appointment for week {}: {}", i + 1, e.getMessage());
            }
        }

        logger.info("Created {} recurring appointments starting from ID={}",
                appointments.size(), firstAppointment.getId());

        return appointments;
    }

    /**
     * Gets available time slots for a vet on a specific date.
     * 
     * @param vetId the ID of the veterinarian
     * @param date the date to check
     * @param durationMinutes the appointment duration
     * @return list of available start times
     */
    @Transactional(readOnly = true)
    public List<LocalTime> getAvailableTimeSlots(Integer vetId, LocalDate date, int durationMinutes) {
        List<LocalTime> availableSlots = new ArrayList<>();
        DayOfWeek dayOfWeek = date.getDayOfWeek();

        Optional<VetSchedule> scheduleOpt = vetScheduleRepository
                .findActiveByVetIdAndDayOfWeek(vetId, dayOfWeek);
        if (scheduleOpt.isEmpty()) {
            return availableSlots;
        }

        VetSchedule schedule = scheduleOpt.get();
        LocalTime currentSlot = schedule.getStartTime();
        LocalTime endTime = schedule.getEndTime();

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<Appointment> existingAppointments = appointmentRepository
                .findByVetIdAndDateRange(vetId, startOfDay, endOfDay);

        List<VetUnavailability> unavailabilities = vetUnavailabilityRepository
                .findByVetIdAndDateRange(vetId, startOfDay, endOfDay);

        while (currentSlot.plusMinutes(durationMinutes).compareTo(endTime) <= 0) {
            LocalDateTime slotDateTime = date.atTime(currentSlot);
            LocalDateTime slotEndDateTime = slotDateTime.plusMinutes(durationMinutes);

            boolean isAvailable = true;

            if (schedule.getBreakStartTime() != null && schedule.getBreakEndTime() != null) {
                if (currentSlot.compareTo(schedule.getBreakStartTime()) >= 0
                        && currentSlot.compareTo(schedule.getBreakEndTime()) < 0) {
                    isAvailable = false;
                }
            }

            if (isAvailable) {
                for (VetUnavailability unavailability : unavailabilities) {
                    if (unavailability.overlaps(slotDateTime, slotEndDateTime)) {
                        isAvailable = false;
                        break;
                    }
                }
            }

            if (isAvailable) {
                for (Appointment existing : existingAppointments) {
                    if (existing.getStatus().isActive()) {
                        LocalDateTime existingStart = existing.getAppointmentDateTime();
                        LocalDateTime existingEnd = existing.getEndDateTime();
                        LocalDateTime bufferedStart = existingStart.minusMinutes(properties.getBufferMinutes());
                        LocalDateTime bufferedEnd = existingEnd.plusMinutes(properties.getBufferMinutes());

                        if (slotDateTime.isBefore(bufferedEnd) && slotEndDateTime.isAfter(bufferedStart)) {
                            isAvailable = false;
                            break;
                        }
                    }
                }
            }

            if (isAvailable) {
                availableSlots.add(currentSlot);
            }

            currentSlot = currentSlot.plusMinutes(15);
        }

        return availableSlots;
    }

    /**
     * Gets available time slots for any available vet on a specific date.
     * 
     * @param date the date to check
     * @param durationMinutes the appointment duration
     * @param appointmentType optional appointment type for specialty matching
     * @return list of available slots with vet information
     */
    @Transactional(readOnly = true)
    public List<AvailableSlot> getAvailableSlotsAllVets(LocalDate date, int durationMinutes,
            AppointmentType appointmentType) {
        List<AvailableSlot> allSlots = new ArrayList<>();
        List<Vet> vets = new ArrayList<>(vetRepository.findAll());

        for (Vet vet : vets) {
            if (appointmentType != null && appointmentType.isRequiresSpecialty()) {
                boolean hasRequiredSpecialty = vet.getSpecialties().stream()
                        .anyMatch(s -> s.getName().toLowerCase()
                                .contains(appointmentType.name().toLowerCase()));
                if (!hasRequiredSpecialty) {
                    continue;
                }
            }

            List<LocalTime> vetSlots = getAvailableTimeSlots(vet.getId(), date, durationMinutes);
            for (LocalTime slot : vetSlots) {
                allSlots.add(new AvailableSlot(vet, date, slot, durationMinutes));
            }
        }

        return allSlots.stream()
                .sorted((a, b) -> a.getStartTime().compareTo(b.getStartTime()))
                .collect(Collectors.toList());
    }

    /**
     * Finds all appointments for a pet.
     * 
     * @param petId the ID of the pet
     * @return list of appointments
     */
    @Transactional(readOnly = true)
    public List<Appointment> findAppointmentsByPet(Integer petId) {
        return appointmentRepository.findByPetIdOrderByAppointmentDateTimeDesc(petId);
    }

    /**
     * Finds all appointments for a vet.
     * 
     * @param vetId the ID of the vet
     * @return list of appointments
     */
    @Transactional(readOnly = true)
    public List<Appointment> findAppointmentsByVet(Integer vetId) {
        return appointmentRepository.findByVetIdOrderByAppointmentDateTimeDesc(vetId);
    }

    /**
     * Finds appointments within a date range.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of appointments
     */
    @Transactional(readOnly = true)
    public List<Appointment> findAppointmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findByDateRange(startDate, endDate);
    }

    /**
     * Finds appointments by status.
     * 
     * @param status the appointment status
     * @return list of appointments
     */
    @Transactional(readOnly = true)
    public List<Appointment> findAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatus(status);
    }

    /**
     * Finds an appointment by ID.
     * 
     * @param id the appointment ID
     * @return the appointment if found
     */
    @Transactional(readOnly = true)
    public Optional<Appointment> findById(Integer id) {
        return appointmentRepository.findById(id);
    }

    /**
     * Gets all appointments (for admin view).
     * 
     * @return list of all appointments
     */
    @Transactional(readOnly = true)
    public List<Appointment> findAllAppointments() {
        return appointmentRepository.findAll();
    }

    /**
     * Processes appointment reminders (batch job simulation).
     * Finds appointments needing reminders and marks them as sent.
     * 
     * @return number of reminders processed
     */
    @Transactional
    public int processAppointmentReminders() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("UTC"));
        LocalDateTime reminderThreshold = now.plusHours(properties.getReminderHoursBefore());

        List<Appointment> appointmentsNeedingReminders = appointmentRepository
                .findAppointmentsNeedingReminders(now, reminderThreshold);

        int count = 0;
        for (Appointment appointment : appointmentsNeedingReminders) {
            simulateSendReminderEmail(appointment);
            simulateSendReminderSms(appointment);
            appointment.setReminderSent(true);
            appointmentRepository.save(appointment);
            count++;
        }

        logger.info("Processed {} appointment reminders", count);
        return count;
    }

    /**
     * Gets appointment statistics by type.
     * 
     * @return list of type counts
     */
    @Transactional(readOnly = true)
    public List<Object[]> getAppointmentStatsByType() {
        return appointmentRepository.countByAppointmentType();
    }

    /**
     * Gets appointment statistics per vet.
     * 
     * @return list of vet appointment counts
     */
    @Transactional(readOnly = true)
    public List<Object[]> getAppointmentStatsPerVet() {
        return appointmentRepository.countAppointmentsPerVet();
    }

    /**
     * Saves a vet schedule.
     * 
     * @param schedule the schedule to save
     * @return the saved schedule
     */
    @Transactional
    public VetSchedule saveVetSchedule(VetSchedule schedule) {
        return vetScheduleRepository.save(schedule);
    }

    /**
     * Finds schedules for a vet.
     * 
     * @param vetId the vet ID
     * @return list of schedules
     */
    @Transactional(readOnly = true)
    public List<VetSchedule> findSchedulesByVet(Integer vetId) {
        return vetScheduleRepository.findByVetId(vetId);
    }

    /**
     * Saves a vet unavailability period.
     * 
     * @param unavailability the unavailability to save
     * @return the saved unavailability
     */
    @Transactional
    public VetUnavailability saveVetUnavailability(VetUnavailability unavailability) {
        return vetUnavailabilityRepository.save(unavailability);
    }

    /**
     * Finds unavailability periods for a vet.
     * 
     * @param vetId the vet ID
     * @return list of unavailability periods
     */
    @Transactional(readOnly = true)
    public List<VetUnavailability> findUnavailabilityByVet(Integer vetId) {
        return vetUnavailabilityRepository.findByVetId(vetId);
    }

    /**
     * Deletes an unavailability period.
     * 
     * @param id the unavailability ID
     */
    @Transactional
    public void deleteUnavailability(Integer id) {
        vetUnavailabilityRepository.deleteById(id);
    }

    private void validateAppointmentTime(Appointment appointment) {
        LocalDateTime appointmentTime = appointment.getAppointmentDateTime();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("UTC"));

        boolean isEmergency = appointment.getAppointmentType() == AppointmentType.EMERGENCY;

        if (!isEmergency && appointmentTime.isBefore(now.plusHours(properties.getMinHoursInAdvance()))) {
            throw new InvalidAppointmentTimeException(
                    "Appointments must be at least " + properties.getMinHoursInAdvance() + " hours in the future",
                    appointmentTime, "MIN_HOURS_IN_ADVANCE");
        }

        if (appointmentTime.isAfter(now.plusMonths(properties.getMaxMonthsInAdvance()))) {
            throw new InvalidAppointmentTimeException(
                    "Appointments cannot be scheduled more than " + properties.getMaxMonthsInAdvance()
                            + " months in advance",
                    appointmentTime, "MAX_MONTHS_IN_ADVANCE");
        }

        if (!properties.isValidDuration(appointment.getDurationMinutes())) {
            throw new InvalidAppointmentTimeException(
                    "Invalid appointment duration. Allowed durations: " + properties.getAllowedDurations(),
                    appointmentTime, "INVALID_DURATION");
        }
    }

    private void validateVetAvailability(Appointment appointment) {
        Integer vetId = appointment.getVet().getId();
        LocalDateTime appointmentTime = appointment.getAppointmentDateTime();
        LocalDateTime appointmentEnd = appointment.getEndDateTime();
        DayOfWeek dayOfWeek = appointmentTime.getDayOfWeek();

        Optional<VetSchedule> scheduleOpt = vetScheduleRepository
                .findActiveByVetIdAndDayOfWeek(vetId, dayOfWeek);

        boolean isEmergency = appointment.getAppointmentType() == AppointmentType.EMERGENCY;

        if (scheduleOpt.isEmpty() && !isEmergency) {
            throw new VetUnavailableException(
                    "Veterinarian does not work on " + dayOfWeek,
                    vetId, appointmentTime, "No schedule for " + dayOfWeek);
        }

        if (scheduleOpt.isPresent() && !isEmergency) {
            VetSchedule schedule = scheduleOpt.get();
            LocalTime appointmentTimeOfDay = appointmentTime.toLocalTime();
            LocalTime appointmentEndTimeOfDay = appointmentEnd.toLocalTime();

            if (appointmentTimeOfDay.isBefore(schedule.getStartTime())
                    || appointmentEndTimeOfDay.isAfter(schedule.getEndTime())) {
                throw new VetUnavailableException(
                        "Appointment time is outside business hours (" + schedule.getStartTime()
                                + " - " + schedule.getEndTime() + ")",
                        vetId, appointmentTime, "Outside business hours");
            }

            if (schedule.getBreakStartTime() != null && schedule.getBreakEndTime() != null) {
                if (appointmentTimeOfDay.isBefore(schedule.getBreakEndTime())
                        && appointmentEndTimeOfDay.isAfter(schedule.getBreakStartTime())) {
                    throw new VetUnavailableException(
                            "Appointment overlaps with vet's break time",
                            vetId, appointmentTime, "During break time");
                }
            }
        }

        boolean hasUnavailability = vetUnavailabilityRepository
                .hasOverlappingUnavailability(vetId, appointmentTime, appointmentEnd);
        if (hasUnavailability && !isEmergency) {
            List<VetUnavailability> unavailabilities = vetUnavailabilityRepository
                    .findUnavailabilityAtDateTime(vetId, appointmentTime);
            String reason = unavailabilities.isEmpty() ? "Unavailable"
                    : unavailabilities.get(0).getUnavailabilityType().getDisplayName();
            throw new VetUnavailableException(
                    "Veterinarian is unavailable during this time",
                    vetId, appointmentTime, reason);
        }
    }

    private void checkForConflicts(Appointment appointment, Integer excludeId) {
        Integer vetId = appointment.getVet().getId();
        LocalDateTime proposedStart = appointment.getAppointmentDateTime()
                .minusMinutes(properties.getBufferMinutes());
        LocalDateTime proposedEnd = appointment.getEndDateTime()
                .plusMinutes(properties.getBufferMinutes());

        List<Appointment> potentialConflicts = appointmentRepository
                .findConflictingAppointmentsWithLock(vetId, proposedStart, proposedEnd, excludeId);

        for (Appointment existing : potentialConflicts) {
            LocalDateTime existingEnd = existing.getEndDateTime();
            if (proposedStart.isBefore(existingEnd)) {
                throw new AppointmentConflictException(
                        "Time slot conflicts with existing appointment",
                        existing.getId(), appointment.getAppointmentDateTime(), vetId);
            }
        }
    }

    private void checkDailyAppointmentLimit(Appointment appointment) {
        Integer vetId = appointment.getVet().getId();
        LocalDate date = appointment.getAppointmentDateTime().toLocalDate();
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        long count = appointmentRepository.countActiveAppointmentsForVetOnDate(vetId, startOfDay, endOfDay);

        Optional<VetSchedule> scheduleOpt = vetScheduleRepository
                .findActiveByVetIdAndDayOfWeek(vetId, date.getDayOfWeek());
        int maxAppointments = scheduleOpt.map(VetSchedule::getMaxAppointmentsPerDay)
                .orElse(properties.getMaxAppointmentsPerDay());

        boolean isEmergency = appointment.getAppointmentType() == AppointmentType.EMERGENCY;

        if (count >= maxAppointments && !isEmergency) {
            throw new AppointmentConflictException(
                    "Maximum daily appointments (" + maxAppointments + ") reached for this veterinarian");
        }
    }

    private void processWaitlistAfterCancellation(Integer vetId, LocalDateTime cancelledTime) {
        List<Appointment> waitlisted = appointmentRepository.findWaitlistedAppointmentsByVet(vetId);
        for (Appointment waitlistAppointment : waitlisted) {
            if (Math.abs(ChronoUnit.HOURS.between(waitlistAppointment.getAppointmentDateTime(),
                    cancelledTime)) <= 24) {
                try {
                    waitlistAppointment.setAppointmentDateTime(cancelledTime);
                    waitlistAppointment.setStatus(AppointmentStatus.SCHEDULED);
                    appointmentRepository.save(waitlistAppointment);
                    simulateSendWaitlistNotification(waitlistAppointment);
                    logger.info("Waitlisted appointment ID={} moved to cancelled slot", waitlistAppointment.getId());
                    break;
                } catch (Exception e) {
                    logger.warn("Could not move waitlisted appointment: {}", e.getMessage());
                }
            }
        }
    }

    private void simulateSendConfirmationEmail(Appointment appointment) {
        if (properties.isEnableEmailNotifications()) {
            logger.info("[SIMULATED EMAIL] Confirmation sent to owner of {} for appointment on {}",
                    appointment.getPet().getName(), appointment.getAppointmentDateTime());
        }
    }

    private void simulateSendReminderEmail(Appointment appointment) {
        if (properties.isEnableEmailNotifications()) {
            logger.info("[SIMULATED EMAIL] Reminder sent to owner of {} for appointment on {}",
                    appointment.getPet().getName(), appointment.getAppointmentDateTime());
        }
    }

    private void simulateSendReminderSms(Appointment appointment) {
        if (properties.isEnableSmsNotifications()) {
            logger.info("[SIMULATED SMS] Reminder sent for appointment ID={} on {}",
                    appointment.getId(), appointment.getAppointmentDateTime());
        }
    }

    private void simulateSendWaitlistNotification(Appointment appointment) {
        logger.info("[SIMULATED NOTIFICATION] Waitlist slot available for appointment ID={}",
                appointment.getId());
    }

    /**
     * DTO class representing an available time slot with vet information.
     */
    public static class AvailableSlot {
        private final Vet vet;
        private final LocalDate date;
        private final LocalTime startTime;
        private final int durationMinutes;

        public AvailableSlot(Vet vet, LocalDate date, LocalTime startTime, int durationMinutes) {
            this.vet = vet;
            this.date = date;
            this.startTime = startTime;
            this.durationMinutes = durationMinutes;
        }

        public Vet getVet() {
            return vet;
        }

        public LocalDate getDate() {
            return date;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public int getDurationMinutes() {
            return durationMinutes;
        }

        public LocalTime getEndTime() {
            return startTime.plusMinutes(durationMinutes);
        }
    }

}
