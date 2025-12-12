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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.AppointmentStatus;
import org.springframework.samples.petclinic.backend.appointment.AppointmentType;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vaadin view for managing appointments (admin/vet view).
 * 
 * <p>Provides a comprehensive management interface with paginated grid,
 * filtering, search, quick actions, and bulk operations support.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentManagementPresenter
 */
@Route(value = "appointments/manage", layout = MainLayout.class)
@PageTitle("Manage Appointments | PetClinic")
public class AppointmentManagementView extends VerticalLayout {

    private final AppointmentManagementPresenter presenter;

    private Grid<Appointment> appointmentGrid;
    private ComboBox<Vet> vetFilter;
    private ComboBox<AppointmentStatus> statusFilter;
    private ComboBox<AppointmentType> typeFilter;
    private TextField searchField;
    private List<Appointment> allAppointments;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm");

    @Autowired
    public AppointmentManagementView(AppointmentManagementPresenter presenter) {
        this.presenter = presenter;
        this.presenter.setView(this);

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(createHeader());
        add(createFilters());
        add(createGrid());
        add(createBulkActions());

        loadAppointments();
    }

    private HorizontalLayout createHeader() {
        H2 title = new H2(getTranslation("appointment.manage.title"));

        Button calendarButton = new Button(getTranslation("appointment.calendar.view"), VaadinIcon.CALENDAR.create());
        calendarButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/calendar")));

        Button bookButton = new Button(getTranslation("appointment.book.new"), VaadinIcon.PLUS.create());
        bookButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        bookButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/book")));

        Button scheduleButton = new Button(getTranslation("appointment.vet.schedule"), VaadinIcon.CLOCK.create());
        scheduleButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/vet-schedule")));

        Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
        refreshButton.addClickListener(e -> loadAppointments());

        HorizontalLayout header = new HorizontalLayout(title, calendarButton, bookButton, scheduleButton, refreshButton);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    private HorizontalLayout createFilters() {
        vetFilter = new ComboBox<>(getTranslation("appointment.filter.vet"));
        vetFilter.setItems(presenter.getAllVets());
        vetFilter.setItemLabelGenerator(v -> "Dr. " + v.getFirstName() + " " + v.getLastName());
        vetFilter.setClearButtonVisible(true);
        vetFilter.addValueChangeListener(e -> applyFilters());

        statusFilter = new ComboBox<>(getTranslation("appointment.filter.status"));
        statusFilter.setItems(AppointmentStatus.values());
        statusFilter.setItemLabelGenerator(AppointmentStatus::getDisplayName);
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> applyFilters());

        typeFilter = new ComboBox<>(getTranslation("appointment.filter.type"));
        typeFilter.setItems(AppointmentType.values());
        typeFilter.setItemLabelGenerator(AppointmentType::getDisplayName);
        typeFilter.setClearButtonVisible(true);
        typeFilter.addValueChangeListener(e -> applyFilters());

        searchField = new TextField();
        searchField.setPlaceholder(getTranslation("appointment.search.placeholder"));
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> applyFilters());

        Button clearFilters = new Button(getTranslation("appointment.filter.clear"), e -> {
            vetFilter.clear();
            statusFilter.clear();
            typeFilter.clear();
            searchField.clear();
        });

        HorizontalLayout filters = new HorizontalLayout(vetFilter, statusFilter, typeFilter, searchField, clearFilters);
        filters.setAlignItems(FlexComponent.Alignment.END);
        filters.setFlexGrow(1, searchField);
        return filters;
    }

    private VerticalLayout createGrid() {
        VerticalLayout gridContainer = new VerticalLayout();
        gridContainer.setPadding(false);
        gridContainer.setSizeFull();

        appointmentGrid = new Grid<>(Appointment.class, false);
        appointmentGrid.setSelectionMode(Grid.SelectionMode.MULTI);
        appointmentGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        appointmentGrid.setSizeFull();

        appointmentGrid.addColumn(a -> a.getAppointmentDateTime().format(DATE_TIME_FORMATTER))
                .setHeader(getTranslation("appointment.datetime"))
                .setSortable(true)
                .setAutoWidth(true);

        appointmentGrid.addColumn(a -> a.getPet().getName())
                .setHeader(getTranslation("appointment.pet"))
                .setSortable(true)
                .setAutoWidth(true);

        appointmentGrid.addColumn(a -> a.getPet().getOwner().getLastName())
                .setHeader(getTranslation("appointment.owner"))
                .setSortable(true)
                .setAutoWidth(true);

        appointmentGrid.addColumn(a -> "Dr. " + a.getVet().getLastName())
                .setHeader(getTranslation("appointment.vet"))
                .setSortable(true)
                .setAutoWidth(true);

        appointmentGrid.addColumn(a -> a.getAppointmentType().getDisplayName())
                .setHeader(getTranslation("appointment.type"))
                .setSortable(true)
                .setAutoWidth(true);

        appointmentGrid.addColumn(a -> a.getDurationMinutes() + " min")
                .setHeader(getTranslation("appointment.duration"))
                .setAutoWidth(true);

        appointmentGrid.addComponentColumn(this::createStatusBadge)
                .setHeader(getTranslation("appointment.status"))
                .setAutoWidth(true);

        appointmentGrid.addComponentColumn(this::createActionButtons)
                .setHeader(getTranslation("appointment.actions"))
                .setAutoWidth(true);

        gridContainer.add(appointmentGrid);
        return gridContainer;
    }

    private Span createStatusBadge(Appointment appointment) {
        Span badge = new Span(appointment.getStatus().getDisplayName());
        badge.getStyle()
                .set("background-color", appointment.getStatus().getColorCode())
                .set("color", "white")
                .set("padding", "2px 8px")
                .set("border-radius", "4px")
                .set("font-size", "0.85em");
        return badge;
    }

    private HorizontalLayout createActionButtons(Appointment appointment) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        if (appointment.getStatus() == AppointmentStatus.SCHEDULED) {
            Button confirmBtn = new Button(new Icon(VaadinIcon.CHECK));
            confirmBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
            confirmBtn.getElement().setAttribute("title", getTranslation("appointment.action.confirm"));
            confirmBtn.addClickListener(e -> confirmAppointment(appointment));
            actions.add(confirmBtn);
        }

        if (appointment.getStatus() == AppointmentStatus.CONFIRMED) {
            Button completeBtn = new Button(new Icon(VaadinIcon.CHECK_CIRCLE));
            completeBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
            completeBtn.getElement().setAttribute("title", getTranslation("appointment.action.complete"));
            completeBtn.addClickListener(e -> showCompleteDialog(appointment));
            actions.add(completeBtn);

            Button noShowBtn = new Button(new Icon(VaadinIcon.BAN));
            noShowBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST, ButtonVariant.LUMO_SMALL);
            noShowBtn.getElement().setAttribute("title", getTranslation("appointment.action.noshow"));
            noShowBtn.addClickListener(e -> markAsNoShow(appointment));
            actions.add(noShowBtn);
        }

        if (appointment.canBeRescheduled()) {
            Button rescheduleBtn = new Button(new Icon(VaadinIcon.CALENDAR_CLOCK));
            rescheduleBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            rescheduleBtn.getElement().setAttribute("title", getTranslation("appointment.action.reschedule"));
            rescheduleBtn.addClickListener(e -> showRescheduleDialog(appointment));
            actions.add(rescheduleBtn);
        }

        if (appointment.canBeCancelled()) {
            Button cancelBtn = new Button(new Icon(VaadinIcon.CLOSE));
            cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            cancelBtn.getElement().setAttribute("title", getTranslation("appointment.action.cancel"));
            cancelBtn.addClickListener(e -> showCancelDialog(appointment));
            actions.add(cancelBtn);
        }

        return actions;
    }

    private HorizontalLayout createBulkActions() {
        MenuBar bulkMenu = new MenuBar();
        bulkMenu.addItem(getTranslation("appointment.bulk.confirm"), e -> bulkConfirm());
        bulkMenu.addItem(getTranslation("appointment.bulk.cancel"), e -> showBulkCancelDialog());

        Button sendReminders = new Button(getTranslation("appointment.send.reminders"), VaadinIcon.ENVELOPE.create());
        sendReminders.addClickListener(e -> sendReminders());

        Button showStats = new Button(getTranslation("appointment.show.stats"), VaadinIcon.CHART.create());
        showStats.addClickListener(e -> showStatisticsDialog());

        Span selectedCount = new Span();
        selectedCount.setId("selected-count");

        appointmentGrid.addSelectionListener(e -> {
            int count = e.getAllSelectedItems().size();
            selectedCount.setText(count > 0 ? count + " " + getTranslation("appointment.selected") : "");
        });

        HorizontalLayout bulkActions = new HorizontalLayout(bulkMenu, sendReminders, showStats, selectedCount);
        bulkActions.setAlignItems(FlexComponent.Alignment.CENTER);
        return bulkActions;
    }

    private void loadAppointments() {
        allAppointments = presenter.loadAllAppointments();
        applyFilters();
    }

    private void applyFilters() {
        Integer vetId = vetFilter.getValue() != null ? vetFilter.getValue().getId() : null;
        AppointmentStatus status = statusFilter.getValue();
        AppointmentType type = typeFilter.getValue();
        String search = searchField.getValue();

        List<Appointment> filtered = presenter.filterAppointments(allAppointments, vetId, status, type, search);
        appointmentGrid.setItems(filtered);
    }

    private void confirmAppointment(Appointment appointment) {
        try {
            presenter.confirmAppointment(appointment.getId());
            Notification.show(getTranslation("appointment.confirmed.success"), 3000,
                    Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            loadAppointments();
        } catch (Exception e) {
            Notification.show(e.getMessage(), 3000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void showCompleteDialog(Appointment appointment) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.complete.title"));

        TextArea vetNotesField = new TextArea(getTranslation("appointment.vet.notes"));
        vetNotesField.setWidthFull();
        vetNotesField.setPlaceholder(getTranslation("appointment.vet.notes.placeholder"));

        Button completeBtn = new Button(getTranslation("appointment.action.complete"), e -> {
            try {
                presenter.completeAppointment(appointment.getId(), vetNotesField.getValue());
                Notification.show(getTranslation("appointment.completed.success"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadAppointments();
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        completeBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button closeBtn = new Button(getTranslation("cancel"), e -> dialog.close());

        dialog.add(vetNotesField);
        dialog.getFooter().add(closeBtn, completeBtn);
        dialog.open();
    }

    private void markAsNoShow(Appointment appointment) {
        try {
            presenter.markAsNoShow(appointment.getId());
            Notification.show(getTranslation("appointment.noshow.success"), 3000,
                    Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            loadAppointments();
        } catch (Exception e) {
            Notification.show(e.getMessage(), 3000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void showRescheduleDialog(Appointment appointment) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.reschedule.title"));

        DateTimePicker dateTimePicker = new DateTimePicker(getTranslation("appointment.new.datetime"));
        dateTimePicker.setValue(appointment.getAppointmentDateTime());
        dateTimePicker.setMin(LocalDateTime.now().plusHours(2));

        Button rescheduleBtn = new Button(getTranslation("appointment.action.reschedule"), e -> {
            if (dateTimePicker.isEmpty()) {
                Notification.show(getTranslation("appointment.error.datetime.required"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            try {
                presenter.rescheduleAppointment(appointment.getId(), dateTimePicker.getValue());
                Notification.show(getTranslation("appointment.rescheduled.success"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadAppointments();
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        rescheduleBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button closeBtn = new Button(getTranslation("cancel"), e -> dialog.close());

        dialog.add(dateTimePicker);
        dialog.getFooter().add(closeBtn, rescheduleBtn);
        dialog.open();
    }

    private void showCancelDialog(Appointment appointment) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.cancel.title"));

        TextArea reasonField = new TextArea(getTranslation("appointment.cancel.reason"));
        reasonField.setWidthFull();
        reasonField.setRequired(true);

        Button cancelBtn = new Button(getTranslation("appointment.action.cancel"), e -> {
            if (reasonField.isEmpty()) {
                Notification.show(getTranslation("appointment.cancel.reason.required"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            try {
                presenter.cancelAppointment(appointment.getId(), reasonField.getValue());
                Notification.show(getTranslation("appointment.cancelled.success"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadAppointments();
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

        Button closeBtn = new Button(getTranslation("close"), e -> dialog.close());

        dialog.add(reasonField);
        dialog.getFooter().add(closeBtn, cancelBtn);
        dialog.open();
    }

    private void bulkConfirm() {
        Set<Appointment> selected = appointmentGrid.getSelectedItems();
        if (selected.isEmpty()) {
            Notification.show(getTranslation("appointment.bulk.none.selected"), 3000,
                    Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_CONTRAST);
            return;
        }

        List<Integer> ids = selected.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED)
                .map(Appointment::getId)
                .collect(Collectors.toList());

        int count = presenter.bulkConfirm(ids);
        Notification.show(getTranslation("appointment.bulk.confirmed", count), 3000,
                Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        loadAppointments();
    }

    private void showBulkCancelDialog() {
        Set<Appointment> selected = appointmentGrid.getSelectedItems();
        if (selected.isEmpty()) {
            Notification.show(getTranslation("appointment.bulk.none.selected"), 3000,
                    Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_CONTRAST);
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.bulk.cancel.title"));

        TextArea reasonField = new TextArea(getTranslation("appointment.cancel.reason"));
        reasonField.setWidthFull();
        reasonField.setRequired(true);

        Button cancelBtn = new Button(getTranslation("appointment.bulk.cancel"), e -> {
            if (reasonField.isEmpty()) {
                Notification.show(getTranslation("appointment.cancel.reason.required"), 3000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            List<Integer> ids = selected.stream()
                    .filter(Appointment::canBeCancelled)
                    .map(Appointment::getId)
                    .collect(Collectors.toList());

            int count = presenter.bulkCancel(ids, reasonField.getValue());
            Notification.show(getTranslation("appointment.bulk.cancelled", count), 3000,
                    Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            dialog.close();
            loadAppointments();
        });
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

        Button closeBtn = new Button(getTranslation("close"), e -> dialog.close());

        dialog.add(reasonField);
        dialog.getFooter().add(closeBtn, cancelBtn);
        dialog.open();
    }

    private void sendReminders() {
        int count = presenter.processReminders();
        Notification.show(getTranslation("appointment.reminders.sent", count), 3000,
                Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showStatisticsDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.statistics.title"));
        dialog.setWidth("600px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        H3 byTypeTitle = new H3(getTranslation("appointment.stats.by.type"));
        content.add(byTypeTitle);

        List<Object[]> typeStats = presenter.getStatsByType();
        for (Object[] stat : typeStats) {
            AppointmentType type = (AppointmentType) stat[0];
            Long count = (Long) stat[1];
            HorizontalLayout row = new HorizontalLayout();
            row.add(new Span(type.getDisplayName() + ": " + count));
            content.add(row);
        }

        H3 byVetTitle = new H3(getTranslation("appointment.stats.by.vet"));
        content.add(byVetTitle);

        List<Object[]> vetStats = presenter.getStatsPerVet();
        for (Object[] stat : vetStats) {
            String firstName = (String) stat[1];
            String lastName = (String) stat[2];
            Long count = (Long) stat[3];
            HorizontalLayout row = new HorizontalLayout();
            row.add(new Span("Dr. " + firstName + " " + lastName + ": " + count));
            content.add(row);
        }

        Button closeBtn = new Button(getTranslation("close"), e -> dialog.close());
        dialog.getFooter().add(closeBtn);

        dialog.add(content);
        dialog.open();
    }

}
