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

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the appointment scheduling system.
 * 
 * <p>These properties can be configured in application.properties or application.yml
 * using the prefix "petclinic.appointment".</p>
 * 
 * <h2>Example Configuration</h2>
 * <pre>
 * petclinic.appointment.min-hours-in-advance=2
 * petclinic.appointment.max-months-in-advance=3
 * petclinic.appointment.buffer-minutes=15
 * petclinic.appointment.max-appointments-per-day=8
 * </pre>
 * 
 * @author PetClinic Contributors
 * @see AppointmentService
 */
@Component
@ConfigurationProperties(prefix = "petclinic.appointment")
public class AppointmentProperties {

    private int minHoursInAdvance = 2;

    private int maxMonthsInAdvance = 3;

    private int bufferMinutes = 15;

    private int maxAppointmentsPerDay = 8;

    private LocalTime defaultBusinessHoursStart = LocalTime.of(8, 0);

    private LocalTime defaultBusinessHoursEnd = LocalTime.of(18, 0);

    private List<Integer> allowedDurations = Arrays.asList(15, 30, 45, 60, 90, 120);

    private int reminderHoursBefore = 24;

    private int smsReminderHoursBefore = 2;

    private boolean enableEmailNotifications = true;

    private boolean enableSmsNotifications = true;

    private boolean enableWaitlist = true;

    private int maxWaitlistSize = 10;

    private int maxRecurringWeeks = 12;

    /**
     * Returns the minimum hours in advance an appointment must be scheduled.
     * Default: 2 hours.
     * 
     * @return minimum hours in advance
     */
    public int getMinHoursInAdvance() {
        return minHoursInAdvance;
    }

    public void setMinHoursInAdvance(int minHoursInAdvance) {
        this.minHoursInAdvance = minHoursInAdvance;
    }

    /**
     * Returns the maximum months in advance an appointment can be scheduled.
     * Default: 3 months.
     * 
     * @return maximum months in advance
     */
    public int getMaxMonthsInAdvance() {
        return maxMonthsInAdvance;
    }

    public void setMaxMonthsInAdvance(int maxMonthsInAdvance) {
        this.maxMonthsInAdvance = maxMonthsInAdvance;
    }

    /**
     * Returns the minimum buffer time in minutes between appointments.
     * Default: 15 minutes.
     * 
     * @return buffer minutes
     */
    public int getBufferMinutes() {
        return bufferMinutes;
    }

    public void setBufferMinutes(int bufferMinutes) {
        this.bufferMinutes = bufferMinutes;
    }

    /**
     * Returns the maximum appointments per vet per day.
     * Default: 8 appointments.
     * 
     * @return maximum appointments per day
     */
    public int getMaxAppointmentsPerDay() {
        return maxAppointmentsPerDay;
    }

    public void setMaxAppointmentsPerDay(int maxAppointmentsPerDay) {
        this.maxAppointmentsPerDay = maxAppointmentsPerDay;
    }

    /**
     * Returns the default business hours start time.
     * Default: 8:00 AM.
     * 
     * @return default start time
     */
    public LocalTime getDefaultBusinessHoursStart() {
        return defaultBusinessHoursStart;
    }

    public void setDefaultBusinessHoursStart(LocalTime defaultBusinessHoursStart) {
        this.defaultBusinessHoursStart = defaultBusinessHoursStart;
    }

    /**
     * Returns the default business hours end time.
     * Default: 6:00 PM.
     * 
     * @return default end time
     */
    public LocalTime getDefaultBusinessHoursEnd() {
        return defaultBusinessHoursEnd;
    }

    public void setDefaultBusinessHoursEnd(LocalTime defaultBusinessHoursEnd) {
        this.defaultBusinessHoursEnd = defaultBusinessHoursEnd;
    }

    /**
     * Returns the list of allowed appointment durations in minutes.
     * Default: 15, 30, 45, 60, 90, 120 minutes.
     * 
     * @return list of allowed durations
     */
    public List<Integer> getAllowedDurations() {
        return allowedDurations;
    }

    public void setAllowedDurations(List<Integer> allowedDurations) {
        this.allowedDurations = allowedDurations;
    }

    /**
     * Returns the hours before appointment to send email reminder.
     * Default: 24 hours.
     * 
     * @return reminder hours before
     */
    public int getReminderHoursBefore() {
        return reminderHoursBefore;
    }

    public void setReminderHoursBefore(int reminderHoursBefore) {
        this.reminderHoursBefore = reminderHoursBefore;
    }

    /**
     * Returns the hours before appointment to send SMS reminder.
     * Default: 2 hours.
     * 
     * @return SMS reminder hours before
     */
    public int getSmsReminderHoursBefore() {
        return smsReminderHoursBefore;
    }

    public void setSmsReminderHoursBefore(int smsReminderHoursBefore) {
        this.smsReminderHoursBefore = smsReminderHoursBefore;
    }

    /**
     * Returns whether email notifications are enabled.
     * Default: true.
     * 
     * @return true if email notifications are enabled
     */
    public boolean isEnableEmailNotifications() {
        return enableEmailNotifications;
    }

    public void setEnableEmailNotifications(boolean enableEmailNotifications) {
        this.enableEmailNotifications = enableEmailNotifications;
    }

    /**
     * Returns whether SMS notifications are enabled.
     * Default: true.
     * 
     * @return true if SMS notifications are enabled
     */
    public boolean isEnableSmsNotifications() {
        return enableSmsNotifications;
    }

    public void setEnableSmsNotifications(boolean enableSmsNotifications) {
        this.enableSmsNotifications = enableSmsNotifications;
    }

    /**
     * Returns whether the waitlist feature is enabled.
     * Default: true.
     * 
     * @return true if waitlist is enabled
     */
    public boolean isEnableWaitlist() {
        return enableWaitlist;
    }

    public void setEnableWaitlist(boolean enableWaitlist) {
        this.enableWaitlist = enableWaitlist;
    }

    /**
     * Returns the maximum size of the waitlist per vet.
     * Default: 10.
     * 
     * @return maximum waitlist size
     */
    public int getMaxWaitlistSize() {
        return maxWaitlistSize;
    }

    public void setMaxWaitlistSize(int maxWaitlistSize) {
        this.maxWaitlistSize = maxWaitlistSize;
    }

    /**
     * Returns the maximum weeks for recurring appointments.
     * Default: 12 weeks.
     * 
     * @return maximum recurring weeks
     */
    public int getMaxRecurringWeeks() {
        return maxRecurringWeeks;
    }

    public void setMaxRecurringWeeks(int maxRecurringWeeks) {
        this.maxRecurringWeeks = maxRecurringWeeks;
    }

    /**
     * Checks if a duration is valid according to the allowed durations.
     * 
     * @param duration the duration to check
     * @return true if the duration is allowed
     */
    public boolean isValidDuration(int duration) {
        return allowedDurations.contains(duration);
    }

}
