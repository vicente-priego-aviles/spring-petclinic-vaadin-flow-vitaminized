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
package org.springframework.samples.petclinic.ui.view.appointment;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.UnavailabilityType;
import org.springframework.samples.petclinic.backend.appointment.VetSchedule;
import org.springframework.samples.petclinic.backend.appointment.VetUnavailability;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vaadin view for managing veterinarian schedules and unavailability.
 * 
 * <p>Provides interfaces for configuring working hours per day,
 * adding unavailability periods, and viewing upcoming appointments.</p>
 * 
 * @author PetClinic Contributors
 * @see VetScheduleManagementPresenter
 */
@Route(value = "appointments/vet-schedule", layout = MainLayout.class)
@PageTitle("Vet Schedule Management | PetClinic")
public class VetScheduleManagementView extends VerticalLayout {

    private final VetScheduleManagementPresenter presenter;

    private ComboBox<Vet> vetSelect;
    private VerticalLayout scheduleContainer;
    private VerticalLayout unavailabilityContainer;
    private VerticalLayout appointmentsContainer;
    private Vet selectedVet;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    public VetScheduleManagementView(VetScheduleManagementPresenter presenter) {
        this.presenter = presenter;
        this.presenter.setView(this);

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(createHeader());
        add(createVetSelector());
        add(createTabbedContent());
    }

    private HorizontalLayout createHeader() {
        H2 title = new H2(getTranslation("appointment.vet.schedule.title"));

        Button calendarButton = new Button(getTranslation("appointment.calendar.view"), VaadinIcon.CALENDAR.create());
        calendarButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/calendar")));

        Button manageButton = new Button(getTranslation("appointment.manage"), VaadinIcon.COG.create());
        manageButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/manage")));

        HorizontalLayout header = new HorizontalLayout(title, calendarButton, manageButton);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    private HorizontalLayout createVetSelector() {
        vetSelect = new ComboBox<>(getTranslation("appointment.select.vet"));
        vetSelect.setItems(presenter.getAllVets());
        vetSelect.setItemLabelGenerator(v -> "Dr. " + v.getFirstName() + " " + v.getLastName());
        vetSelect.setRequired(true);
        vetSelect.setWidth("300px");
        vetSelect.addValueChangeListener(e -> {
            selectedVet = e.getValue();
            if (selectedVet != null) {
                loadVetData();
            }
        });

        HorizontalLayout selector = new HorizontalLayout(vetSelect);
        selector.setAlignItems(FlexComponent.Alignment.END);
        return selector;
    }

    private VerticalLayout createTabbedContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSizeFull();

        Tab scheduleTab = new Tab(getTranslation("appointment.schedule.working.hours"));
        Tab unavailabilityTab = new Tab(getTranslation("appointment.schedule.unavailability"));
        Tab appointmentsTab = new Tab(getTranslation("appointment.schedule.upcoming"));

        Tabs tabs = new Tabs(scheduleTab, unavailabilityTab, appointmentsTab);

        scheduleContainer = new VerticalLayout();
        scheduleContainer.setPadding(false);

        unavailabilityContainer = new VerticalLayout();
        unavailabilityContainer.setPadding(false);
        unavailabilityContainer.setVisible(false);

        appointmentsContainer = new VerticalLayout();
        appointmentsContainer.setPadding(false);
        appointmentsContainer.setVisible(false);

        tabs.addSelectedChangeListener(e -> {
            scheduleContainer.setVisible(e.getSelectedTab() == scheduleTab);
            unavailabilityContainer.setVisible(e.getSelectedTab() == unavailabilityTab);
            appointmentsContainer.setVisible(e.getSelectedTab() == appointmentsTab);
        });

        content.add(tabs, scheduleContainer, unavailabilityContainer, appointmentsContainer);
        return content;
    }

    private void loadVetData() {
        loadSchedules();
        loadUnavailability();
        loadUpcomingAppointments();
    }

    private void loadSchedules() {
        scheduleContainer.removeAll();

        if (selectedVet == null) {
            scheduleContainer.add(new Span(getTranslation("appointment.select.vet.first")));
            return;
        }

        H3 title = new H3(getTranslation("appointment.schedule.working.hours.for") + " Dr. "
                + selectedVet.getFirstName() + " " + selectedVet.getLastName());

        Button addButton = new Button(getTranslation("appointment.schedule.add"), VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> showAddScheduleDialog());

        HorizontalLayout header = new HorizontalLayout(title, addButton);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        List<VetSchedule> schedules = presenter.getSchedulesForVet(selectedVet.getId());

        Grid<VetSchedule> grid = new Grid<>(VetSchedule.class, false);
        grid.addColumn(s -> s.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                .setHeader(getTranslation("appointment.schedule.day"))
                .setSortable(true);
        grid.addColumn(s -> s.getStartTime().format(TIME_FORMATTER) + " - " + s.getEndTime().format(TIME_FORMATTER))
                .setHeader(getTranslation("appointment.schedule.hours"));
        grid.addColumn(s -> {
            if (s.getBreakStartTime() != null && s.getBreakEndTime() != null) {
                return s.getBreakStartTime().format(TIME_FORMATTER) + " - " + s.getBreakEndTime().format(TIME_FORMATTER);
            }
            return "-";
        }).setHeader(getTranslation("appointment.schedule.break"));
        grid.addColumn(VetSchedule::getMaxAppointmentsPerDay)
                .setHeader(getTranslation("appointment.schedule.max.appointments"));
        grid.addComponentColumn(s -> {
            Span badge = new Span(s.getIsActive() ? getTranslation("active") : getTranslation("inactive"));
            badge.getStyle()
                    .set("background-color", s.getIsActive() ? "#27ae60" : "#95a5a6")
                    .set("color", "white")
                    .set("padding", "2px 8px")
                    .set("border-radius", "4px");
            return badge;
        }).setHeader(getTranslation("appointment.schedule.status"));
        grid.addComponentColumn(this::createScheduleActions)
                .setHeader(getTranslation("appointment.actions"));

        grid.setItems(schedules);
        grid.setHeight("300px");

        scheduleContainer.add(header, grid);
    }

    private HorizontalLayout createScheduleActions(VetSchedule schedule) {
        HorizontalLayout actions = new HorizontalLayout();

        Button editBtn = new Button(new Icon(VaadinIcon.EDIT));
        editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        editBtn.addClickListener(e -> showEditScheduleDialog(schedule));

        Button toggleBtn = new Button(new Icon(schedule.getIsActive() ? VaadinIcon.PAUSE : VaadinIcon.PLAY));
        toggleBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        toggleBtn.addClickListener(e -> {
            schedule.setIsActive(!schedule.getIsActive());
            presenter.updateSchedule(schedule);
            loadSchedules();
        });

        actions.add(editBtn, toggleBtn);
        return actions;
    }

    private void showAddScheduleDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.schedule.add"));
        dialog.setWidth("500px");

        FormLayout form = new FormLayout();

        ComboBox<DayOfWeek> daySelect = new ComboBox<>(getTranslation("appointment.schedule.day"));
        daySelect.setItems(DayOfWeek.values());
        daySelect.setItemLabelGenerator(d -> d.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        daySelect.setRequired(true);

        TimePicker startTime = new TimePicker(getTranslation("appointment.schedule.start.time"));
        startTime.setValue(LocalTime.of(8, 0));
        startTime.setRequired(true);

        TimePicker endTime = new TimePicker(getTranslation("appointment.schedule.end.time"));
        endTime.setValue(LocalTime.of(18, 0));
        endTime.setRequired(true);

        TimePicker breakStart = new TimePicker(getTranslation("appointment.schedule.break.start"));
        breakStart.setValue(LocalTime.of(12, 0));

        TimePicker breakEnd = new TimePicker(getTranslation("appointment.schedule.break.end"));
        breakEnd.setValue(LocalTime.of(13, 0));

        IntegerField maxAppointments = new IntegerField(getTranslation("appointment.schedule.max.appointments"));
        maxAppointments.setValue(8);
        maxAppointments.setMin(1);
        maxAppointments.setMax(20);
        maxAppointments.setStepButtonsVisible(true);

        Checkbox isActive = new Checkbox(getTranslation("appointment.schedule.active"));
        isActive.setValue(true);

        form.add(daySelect, startTime, endTime, breakStart, breakEnd, maxAppointments, isActive);

        Button saveBtn = new Button(getTranslation("save"), e -> {
            if (daySelect.isEmpty() || startTime.isEmpty() || endTime.isEmpty()) {
                Notification.show(getTranslation("appointment.schedule.required.fields"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                presenter.saveSchedule(selectedVet, daySelect.getValue(), startTime.getValue(),
                        endTime.getValue(), breakStart.getValue(), breakEnd.getValue(),
                        maxAppointments.getValue(), isActive.getValue());
                Notification.show(getTranslation("appointment.schedule.saved"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadSchedules();
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button(getTranslation("cancel"), e -> dialog.close());

        dialog.add(form);
        dialog.getFooter().add(cancelBtn, saveBtn);
        dialog.open();
    }

    private void showEditScheduleDialog(VetSchedule schedule) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.schedule.edit"));
        dialog.setWidth("500px");

        FormLayout form = new FormLayout();

        Span dayLabel = new Span(schedule.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));

        TimePicker startTime = new TimePicker(getTranslation("appointment.schedule.start.time"));
        startTime.setValue(schedule.getStartTime());
        startTime.setRequired(true);

        TimePicker endTime = new TimePicker(getTranslation("appointment.schedule.end.time"));
        endTime.setValue(schedule.getEndTime());
        endTime.setRequired(true);

        TimePicker breakStart = new TimePicker(getTranslation("appointment.schedule.break.start"));
        breakStart.setValue(schedule.getBreakStartTime());

        TimePicker breakEnd = new TimePicker(getTranslation("appointment.schedule.break.end"));
        breakEnd.setValue(schedule.getBreakEndTime());

        IntegerField maxAppointments = new IntegerField(getTranslation("appointment.schedule.max.appointments"));
        maxAppointments.setValue(schedule.getMaxAppointmentsPerDay());
        maxAppointments.setMin(1);
        maxAppointments.setMax(20);
        maxAppointments.setStepButtonsVisible(true);

        Checkbox isActive = new Checkbox(getTranslation("appointment.schedule.active"));
        isActive.setValue(schedule.getIsActive());

        form.add(dayLabel, startTime, endTime, breakStart, breakEnd, maxAppointments, isActive);

        Button saveBtn = new Button(getTranslation("save"), e -> {
            schedule.setStartTime(startTime.getValue());
            schedule.setEndTime(endTime.getValue());
            schedule.setBreakStartTime(breakStart.getValue());
            schedule.setBreakEndTime(breakEnd.getValue());
            schedule.setMaxAppointmentsPerDay(maxAppointments.getValue());
            schedule.setIsActive(isActive.getValue());

            try {
                presenter.updateSchedule(schedule);
                Notification.show(getTranslation("appointment.schedule.updated"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadSchedules();
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button(getTranslation("cancel"), e -> dialog.close());

        dialog.add(form);
        dialog.getFooter().add(cancelBtn, saveBtn);
        dialog.open();
    }

    private void loadUnavailability() {
        unavailabilityContainer.removeAll();

        if (selectedVet == null) {
            unavailabilityContainer.add(new Span(getTranslation("appointment.select.vet.first")));
            return;
        }

        H3 title = new H3(getTranslation("appointment.unavailability.for") + " Dr. "
                + selectedVet.getFirstName() + " " + selectedVet.getLastName());

        Button addButton = new Button(getTranslation("appointment.unavailability.add"), VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> showAddUnavailabilityDialog());

        HorizontalLayout header = new HorizontalLayout(title, addButton);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        List<VetUnavailability> unavailabilities = presenter.getUnavailabilityForVet(selectedVet.getId());

        Grid<VetUnavailability> grid = new Grid<>(VetUnavailability.class, false);
        grid.addColumn(u -> u.getStartDateTime().format(DATE_TIME_FORMATTER))
                .setHeader(getTranslation("appointment.unavailability.start"))
                .setSortable(true);
        grid.addColumn(u -> u.getEndDateTime().format(DATE_TIME_FORMATTER))
                .setHeader(getTranslation("appointment.unavailability.end"));
        grid.addColumn(u -> u.getUnavailabilityType().getDisplayName())
                .setHeader(getTranslation("appointment.unavailability.type"));
        grid.addColumn(VetUnavailability::getReason)
                .setHeader(getTranslation("appointment.unavailability.reason"));
        grid.addComponentColumn(u -> {
            Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteBtn.addClickListener(e -> {
                presenter.deleteUnavailability(u.getId());
                loadUnavailability();
                Notification.show(getTranslation("appointment.unavailability.deleted"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            });
            return deleteBtn;
        }).setHeader(getTranslation("appointment.actions"));

        grid.setItems(unavailabilities);
        grid.setHeight("300px");

        unavailabilityContainer.add(header, grid);
    }

    private void showAddUnavailabilityDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.unavailability.add"));
        dialog.setWidth("500px");

        FormLayout form = new FormLayout();

        DateTimePicker startDateTime = new DateTimePicker(getTranslation("appointment.unavailability.start"));
        startDateTime.setValue(LocalDateTime.now().plusDays(1).withHour(8).withMinute(0));
        startDateTime.setRequiredIndicatorVisible(true);

        DateTimePicker endDateTime = new DateTimePicker(getTranslation("appointment.unavailability.end"));
        endDateTime.setValue(LocalDateTime.now().plusDays(1).withHour(18).withMinute(0));
        endDateTime.setRequiredIndicatorVisible(true);

        ComboBox<UnavailabilityType> typeSelect = new ComboBox<>(getTranslation("appointment.unavailability.type"));
        typeSelect.setItems(UnavailabilityType.values());
        typeSelect.setItemLabelGenerator(UnavailabilityType::getDisplayName);
        typeSelect.setRequired(true);

        TextArea reasonField = new TextArea(getTranslation("appointment.unavailability.reason"));
        reasonField.setMaxLength(200);
        reasonField.setWidthFull();

        Checkbox isAllDay = new Checkbox(getTranslation("appointment.unavailability.all.day"));

        form.add(startDateTime, endDateTime, typeSelect, reasonField, isAllDay);

        Button saveBtn = new Button(getTranslation("save"), e -> {
            if (startDateTime.isEmpty() || endDateTime.isEmpty() || typeSelect.isEmpty()) {
                Notification.show(getTranslation("appointment.unavailability.required.fields"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                presenter.saveUnavailability(selectedVet, startDateTime.getValue(),
                        endDateTime.getValue(), reasonField.getValue(), typeSelect.getValue(),
                        isAllDay.getValue());
                Notification.show(getTranslation("appointment.unavailability.saved"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadUnavailability();
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button(getTranslation("cancel"), e -> dialog.close());

        dialog.add(form);
        dialog.getFooter().add(cancelBtn, saveBtn);
        dialog.open();
    }

    private void loadUpcomingAppointments() {
        appointmentsContainer.removeAll();

        if (selectedVet == null) {
            appointmentsContainer.add(new Span(getTranslation("appointment.select.vet.first")));
            return;
        }

        H3 title = new H3(getTranslation("appointment.upcoming.for") + " Dr. "
                + selectedVet.getFirstName() + " " + selectedVet.getLastName());

        List<Appointment> appointments = presenter.getUpcomingAppointments(selectedVet.getId());

        Grid<Appointment> grid = new Grid<>(Appointment.class, false);
        grid.addColumn(a -> a.getAppointmentDateTime().format(DATE_TIME_FORMATTER))
                .setHeader(getTranslation("appointment.datetime"))
                .setSortable(true);
        grid.addColumn(a -> a.getPet().getName())
                .setHeader(getTranslation("appointment.pet"));
        grid.addColumn(a -> a.getPet().getOwner().getLastName())
                .setHeader(getTranslation("appointment.owner"));
        grid.addColumn(a -> a.getAppointmentType().getDisplayName())
                .setHeader(getTranslation("appointment.type"));
        grid.addComponentColumn(a -> {
            Span badge = new Span(a.getStatus().getDisplayName());
            badge.getStyle()
                    .set("background-color", a.getStatus().getColorCode())
                    .set("color", "white")
                    .set("padding", "2px 8px")
                    .set("border-radius", "4px");
            return badge;
        }).setHeader(getTranslation("appointment.status"));

        grid.setItems(appointments);
        grid.setHeight("400px");

        appointmentsContainer.add(title, grid);
    }

}
