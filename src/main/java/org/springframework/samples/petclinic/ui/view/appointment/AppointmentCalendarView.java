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

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.AppointmentStatus;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vaadin view for displaying appointments in a calendar format.
 * 
 * <p>Provides monthly and weekly views of appointments with color-coding by status,
 * filtering capabilities, and quick actions for appointment management.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentCalendarPresenter
 */
@Route(value = "appointments/calendar", layout = MainLayout.class)
@PageTitle("Appointment Calendar | PetClinic")
public class AppointmentCalendarView extends VerticalLayout {

    private final AppointmentCalendarPresenter presenter;

    private YearMonth currentMonth;
    private ComboBox<Vet> vetFilter;
    private ComboBox<AppointmentStatus> statusFilter;
    private Div calendarContainer;
    private Grid<Appointment> appointmentGrid;
    private List<Appointment> currentAppointments;
    private List<Appointment> filteredAppointments;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    public AppointmentCalendarView(AppointmentCalendarPresenter presenter) {
        this.presenter = presenter;
        this.presenter.setView(this);
        this.currentMonth = YearMonth.now();

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(createHeader());
        add(createFilters());
        add(createCalendarSection());
        add(createAppointmentList());

        loadAppointments();
    }

    private HorizontalLayout createHeader() {
        H2 title = new H2(getTranslation("appointment.calendar.title"));

        Button bookButton = new Button(getTranslation("appointment.book.new"), VaadinIcon.PLUS.create());
        bookButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        bookButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/book")));

        Button manageButton = new Button(getTranslation("appointment.manage"), VaadinIcon.COG.create());
        manageButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/manage")));

        HorizontalLayout header = new HorizontalLayout(title, bookButton, manageButton);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    private HorizontalLayout createFilters() {
        vetFilter = new ComboBox<>(getTranslation("appointment.filter.vet"));
        vetFilter.setItems(presenter.getAllVets());
        vetFilter.setItemLabelGenerator(v -> v.getFirstName() + " " + v.getLastName());
        vetFilter.setClearButtonVisible(true);
        vetFilter.addValueChangeListener(e -> applyFilters());

        statusFilter = new ComboBox<>(getTranslation("appointment.filter.status"));
        statusFilter.setItems(AppointmentStatus.values());
        statusFilter.setItemLabelGenerator(AppointmentStatus::getDisplayName);
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> applyFilters());

        Button clearFilters = new Button(getTranslation("appointment.filter.clear"), e -> {
            vetFilter.clear();
            statusFilter.clear();
        });

        HorizontalLayout filters = new HorizontalLayout(vetFilter, statusFilter, clearFilters);
        filters.setAlignItems(FlexComponent.Alignment.END);
        return filters;
    }

    private VerticalLayout createCalendarSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);

        HorizontalLayout navigation = createCalendarNavigation();
        calendarContainer = new Div();
        calendarContainer.setWidthFull();

        section.add(navigation, calendarContainer);
        return section;
    }

    private HorizontalLayout createCalendarNavigation() {
        Button prevMonth = new Button(new Icon(VaadinIcon.ARROW_LEFT));
        prevMonth.addClickListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            loadAppointments();
        });

        Button nextMonth = new Button(new Icon(VaadinIcon.ARROW_RIGHT));
        nextMonth.addClickListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            loadAppointments();
        });

        Button today = new Button(getTranslation("appointment.calendar.today"));
        today.addClickListener(e -> {
            currentMonth = YearMonth.now();
            loadAppointments();
        });

        Span monthLabel = new Span();
        monthLabel.setId("month-label");
        monthLabel.getStyle().set("font-size", "1.2em").set("font-weight", "bold");

        HorizontalLayout navigation = new HorizontalLayout(prevMonth, today, nextMonth, monthLabel);
        navigation.setAlignItems(FlexComponent.Alignment.CENTER);
        return navigation;
    }

    private VerticalLayout createAppointmentList() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);

        H3 listTitle = new H3(getTranslation("appointment.list.title"));

        appointmentGrid = new Grid<>(Appointment.class, false);
        appointmentGrid.addColumn(a -> a.getAppointmentDateTime().format(DATE_FORMATTER))
                .setHeader(getTranslation("appointment.date"))
                .setSortable(true);
        appointmentGrid.addColumn(a -> a.getAppointmentDateTime().format(TIME_FORMATTER))
                .setHeader(getTranslation("appointment.time"))
                .setSortable(true);
        appointmentGrid.addColumn(a -> a.getPet().getName())
                .setHeader(getTranslation("appointment.pet"))
                .setSortable(true);
        appointmentGrid.addColumn(a -> a.getVet().getLastName())
                .setHeader(getTranslation("appointment.vet"))
                .setSortable(true);
        appointmentGrid.addColumn(a -> a.getAppointmentType().getDisplayName())
                .setHeader(getTranslation("appointment.type"))
                .setSortable(true);
        appointmentGrid.addComponentColumn(this::createStatusBadge)
                .setHeader(getTranslation("appointment.status"));
        appointmentGrid.addComponentColumn(this::createActionButtons)
                .setHeader(getTranslation("appointment.actions"));

        appointmentGrid.setHeight("400px");
        appointmentGrid.addItemClickListener(e -> showAppointmentDetails(e.getItem()));

        section.add(listTitle, appointmentGrid);
        return section;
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

        if (appointment.canBeCancelled()) {
            Button cancelBtn = new Button(new Icon(VaadinIcon.CLOSE));
            cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            cancelBtn.getElement().setAttribute("title", getTranslation("appointment.action.cancel"));
            cancelBtn.addClickListener(e -> showCancelDialog(appointment));
            actions.add(cancelBtn);
        }

        Button viewBtn = new Button(new Icon(VaadinIcon.EYE));
        viewBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        viewBtn.getElement().setAttribute("title", getTranslation("appointment.action.view"));
        viewBtn.addClickListener(e -> showAppointmentDetails(appointment));
        actions.add(viewBtn);

        return actions;
    }

    private void loadAppointments() {
        currentAppointments = presenter.loadAppointmentsForMonth(
                currentMonth.getYear(), currentMonth.getMonthValue());
        applyFilters();
    }

    private void applyFilters() {
        List<Appointment> filtered = currentAppointments;

        if (vetFilter.getValue() != null) {
            filtered = presenter.filterByVet(filtered, vetFilter.getValue().getId());
        }
        if (statusFilter.getValue() != null) {
            filtered = presenter.filterByStatus(filtered, statusFilter.getValue());
        }

        filteredAppointments = filtered;
        appointmentGrid.setItems(filteredAppointments);
        updateCalendarDisplay();
    }

    private void updateCalendarDisplay() {
        calendarContainer.removeAll();

        Span monthLabel = new Span(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        monthLabel.getStyle().set("font-size", "1.2em").set("font-weight", "bold");

        Div calendarGrid = new Div();
        calendarGrid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(7, 1fr)")
                .set("gap", "4px")
                .set("margin-top", "10px");

        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : dayNames) {
            Div dayHeader = new Div();
            dayHeader.setText(day);
            dayHeader.getStyle()
                    .set("text-align", "center")
                    .set("font-weight", "bold")
                    .set("padding", "8px");
            calendarGrid.add(dayHeader);
        }

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int startDayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;

        for (int i = 0; i < startDayOfWeek; i++) {
            calendarGrid.add(createEmptyDayCell());
        }

        List<Appointment> appointmentsToDisplay = filteredAppointments != null 
                ? filteredAppointments : currentAppointments;
        Map<LocalDate, List<Appointment>> appointmentsByDate = appointmentsToDisplay.stream()
                .collect(Collectors.groupingBy(a -> a.getAppointmentDateTime().toLocalDate()));

        for (int day = 1; day <= currentMonth.lengthOfMonth(); day++) {
            LocalDate date = currentMonth.atDay(day);
            List<Appointment> dayAppointments = appointmentsByDate.get(date);
            calendarGrid.add(createDayCell(date, dayAppointments));
        }

        calendarContainer.add(monthLabel, calendarGrid);
    }

    private Div createEmptyDayCell() {
        Div cell = new Div();
        cell.getStyle()
                .set("min-height", "80px")
                .set("background-color", "#f5f5f5")
                .set("border-radius", "4px");
        return cell;
    }

    private Div createDayCell(LocalDate date, List<Appointment> appointments) {
        Div cell = new Div();
        cell.getStyle()
                .set("min-height", "80px")
                .set("border", "1px solid #e0e0e0")
                .set("border-radius", "4px")
                .set("padding", "4px")
                .set("cursor", "pointer");

        if (date.equals(LocalDate.now())) {
            cell.getStyle().set("background-color", "#e3f2fd");
        }

        Span dayNumber = new Span(String.valueOf(date.getDayOfMonth()));
        dayNumber.getStyle().set("font-weight", "bold");
        cell.add(dayNumber);

        if (appointments != null && !appointments.isEmpty()) {
            Div appointmentIndicators = new Div();
            appointmentIndicators.getStyle().set("margin-top", "4px");

            int count = Math.min(appointments.size(), 3);
            for (int i = 0; i < count; i++) {
                Appointment apt = appointments.get(i);
                Div indicator = new Div();
                indicator.getStyle()
                        .set("background-color", apt.getStatus().getColorCode())
                        .set("color", "white")
                        .set("font-size", "0.7em")
                        .set("padding", "2px 4px")
                        .set("margin-bottom", "2px")
                        .set("border-radius", "2px")
                        .set("overflow", "hidden")
                        .set("text-overflow", "ellipsis")
                        .set("white-space", "nowrap");
                indicator.setText(apt.getAppointmentDateTime().format(TIME_FORMATTER) + " " + apt.getPet().getName());
                appointmentIndicators.add(indicator);
            }

            if (appointments.size() > 3) {
                Span more = new Span("+" + (appointments.size() - 3) + " more");
                more.getStyle().set("font-size", "0.7em").set("color", "#666");
                appointmentIndicators.add(more);
            }

            cell.add(appointmentIndicators);
        }

        cell.addClickListener(e -> showDayAppointments(date, appointments));

        return cell;
    }

    private void showDayAppointments(LocalDate date, List<Appointment> appointments) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.calendar.day") + ": " + date.format(DATE_FORMATTER));
        dialog.setWidth("600px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        if (appointments == null || appointments.isEmpty()) {
            content.add(new Span(getTranslation("appointment.calendar.no.appointments")));
        } else {
            for (Appointment apt : appointments) {
                HorizontalLayout row = new HorizontalLayout();
                row.setWidthFull();
                row.setAlignItems(FlexComponent.Alignment.CENTER);

                Span time = new Span(apt.getAppointmentDateTime().format(TIME_FORMATTER));
                time.getStyle().set("font-weight", "bold").set("min-width", "60px");

                Span pet = new Span(apt.getPet().getName());
                Span vet = new Span("Dr. " + apt.getVet().getLastName());
                Span status = createStatusBadge(apt);

                row.add(time, pet, vet, status);
                row.getStyle().set("padding", "8px").set("border-bottom", "1px solid #eee");
                content.add(row);
            }
        }

        Button closeBtn = new Button(getTranslation("close"), e -> dialog.close());
        dialog.getFooter().add(closeBtn);

        dialog.add(content);
        dialog.open();
    }

    private void showAppointmentDetails(Appointment appointment) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("appointment.details.title"));
        dialog.setWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);

        content.add(createDetailRow(getTranslation("appointment.date"),
                appointment.getAppointmentDateTime().format(DATE_FORMATTER)));
        content.add(createDetailRow(getTranslation("appointment.time"),
                appointment.getAppointmentDateTime().format(TIME_FORMATTER) + " - "
                        + appointment.getEndDateTime().format(TIME_FORMATTER)));
        content.add(createDetailRow(getTranslation("appointment.pet"), appointment.getPet().getName()));
        content.add(createDetailRow(getTranslation("appointment.owner"),
                appointment.getPet().getOwner().getFirstName() + " " + appointment.getPet().getOwner().getLastName()));
        content.add(createDetailRow(getTranslation("appointment.vet"),
                "Dr. " + appointment.getVet().getFirstName() + " " + appointment.getVet().getLastName()));
        content.add(createDetailRow(getTranslation("appointment.type"),
                appointment.getAppointmentType().getDisplayName()));
        content.add(createDetailRow(getTranslation("appointment.status"),
                appointment.getStatus().getDisplayName()));
        content.add(createDetailRow(getTranslation("appointment.reason"), appointment.getReason()));

        if (appointment.getOwnerNotes() != null && !appointment.getOwnerNotes().isEmpty()) {
            content.add(createDetailRow(getTranslation("appointment.owner.notes"), appointment.getOwnerNotes()));
        }
        if (appointment.getVetNotes() != null && !appointment.getVetNotes().isEmpty()) {
            content.add(createDetailRow(getTranslation("appointment.vet.notes"), appointment.getVetNotes()));
        }

        Button closeBtn = new Button(getTranslation("close"), e -> dialog.close());
        dialog.getFooter().add(closeBtn);

        dialog.add(content);
        dialog.open();
    }

    private HorizontalLayout createDetailRow(String label, String value) {
        Span labelSpan = new Span(label + ":");
        labelSpan.getStyle().set("font-weight", "bold").set("min-width", "120px");
        Span valueSpan = new Span(value != null ? value : "-");
        HorizontalLayout row = new HorizontalLayout(labelSpan, valueSpan);
        row.setWidthFull();
        return row;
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

}
