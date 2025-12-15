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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.backend.appointment.Appointment;
import org.springframework.samples.petclinic.backend.appointment.AppointmentService;
import org.springframework.samples.petclinic.backend.appointment.AppointmentType;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.vet.Specialty;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vaadin view for booking new appointments.
 * 
 * <p>Provides a comprehensive booking form with pet selection, vet selection,
 * date/time selection with real-time availability checking, and support for
 * recurring appointments.</p>
 * 
 * @author PetClinic Contributors
 * @see AppointmentBookingPresenter
 */
@Route(value = "appointments/book", layout = MainLayout.class)
@PageTitle("Book Appointment | PetClinic")
public class AppointmentBookingView extends VerticalLayout {

    private final AppointmentBookingPresenter presenter;

    private ComboBox<Owner> ownerSelect;
    private ComboBox<Pet> petSelect;
    private ComboBox<AppointmentType> typeSelect;
    private ComboBox<Vet> vetSelect;
    private DatePicker datePicker;
    private ComboBox<LocalTime> timeSelect;
    private ComboBox<Integer> durationSelect;
    private TextArea reasonField;
    private TextArea notesField;
    private Checkbox recurringCheckbox;
    private IntegerField recurringWeeksField;
    private Checkbox waitlistCheckbox;
    private Div availabilityInfo;
    private Div vetSpecialtiesInfo;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    public AppointmentBookingView(AppointmentBookingPresenter presenter) {
        this.presenter = presenter;
        this.presenter.setView(this);

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(createHeader());
        add(createBookingForm());
    }

    private HorizontalLayout createHeader() {
        H2 title = new H2(getTranslation("appointment.book.title"));

        Button calendarButton = new Button(getTranslation("appointment.calendar.view"), VaadinIcon.CALENDAR.create());
        calendarButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/calendar")));

        HorizontalLayout header = new HorizontalLayout(title, calendarButton);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    private VerticalLayout createBookingForm() {
        VerticalLayout formContainer = new VerticalLayout();
        formContainer.setPadding(false);
        formContainer.setSpacing(true);
        formContainer.setMaxWidth("800px");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2));

        ownerSelect = new ComboBox<>(getTranslation("appointment.select.owner"));
        ownerSelect.setItems(presenter.getAllOwners());
        ownerSelect.setItemLabelGenerator(o -> o.getFirstName() + " " + o.getLastName());
        ownerSelect.setRequired(true);
        ownerSelect.addValueChangeListener(e -> onOwnerSelected(e.getValue()));

        petSelect = new ComboBox<>(getTranslation("appointment.select.pet"));
        petSelect.setEnabled(false);
        petSelect.setItemLabelGenerator(Pet::getName);
        petSelect.setRequired(true);

        typeSelect = new ComboBox<>(getTranslation("appointment.select.type"));
        typeSelect.setItems(AppointmentType.values());
        typeSelect.setItemLabelGenerator(AppointmentType::getDisplayName);
        typeSelect.setRequired(true);
        typeSelect.addValueChangeListener(e -> {
            onTypeSelected(e.getValue());
            updateAvailableSlots();
        });

        vetSelect = new ComboBox<>(getTranslation("appointment.select.vet"));
        vetSelect.setItems(presenter.getAllVets());
        vetSelect.setItemLabelGenerator(v -> "Dr. " + v.getFirstName() + " " + v.getLastName());
        vetSelect.setClearButtonVisible(true);
        vetSelect.setPlaceholder(getTranslation("appointment.any.available.vet"));
        vetSelect.addValueChangeListener(e -> {
            updateVetSpecialties(e.getValue());
            updateAvailableSlots();
        });

        vetSpecialtiesInfo = new Div();
        vetSpecialtiesInfo.getStyle().set("font-size", "0.9em").set("color", "#666");

        datePicker = new DatePicker(getTranslation("appointment.select.date"));
        datePicker.setMin(presenter.getMinBookingDate());
        datePicker.setMax(presenter.getMaxBookingDate());
        datePicker.setRequired(true);
        datePicker.addValueChangeListener(e -> updateAvailableSlots());

        timeSelect = new ComboBox<>(getTranslation("appointment.select.time"));
        timeSelect.setItemLabelGenerator(t -> t.format(TIME_FORMATTER));
        timeSelect.setRequired(true);
        timeSelect.setEnabled(false);

        durationSelect = new ComboBox<>(getTranslation("appointment.select.duration"));
        durationSelect.setItems(presenter.getAllowedDurations());
        durationSelect.setItemLabelGenerator(d -> d + " " + getTranslation("appointment.minutes"));
        durationSelect.setValue(30);
        durationSelect.setRequired(true);
        durationSelect.addValueChangeListener(e -> updateAvailableSlots());

        availabilityInfo = new Div();
        availabilityInfo.getStyle().set("padding", "10px").set("background-color", "#f5f5f5")
                .set("border-radius", "4px").set("margin-top", "10px");

        reasonField = new TextArea(getTranslation("appointment.reason"));
        reasonField.setRequired(true);
        reasonField.setMaxLength(500);
        reasonField.setWidthFull();

        notesField = new TextArea(getTranslation("appointment.owner.notes"));
        notesField.setMaxLength(1000);
        notesField.setWidthFull();
        notesField.setPlaceholder(getTranslation("appointment.notes.placeholder"));

        recurringCheckbox = new Checkbox(getTranslation("appointment.recurring"));
        recurringCheckbox.addValueChangeListener(e -> {
            recurringWeeksField.setVisible(e.getValue());
        });

        recurringWeeksField = new IntegerField(getTranslation("appointment.recurring.weeks"));
        recurringWeeksField.setMin(2);
        recurringWeeksField.setMax(presenter.getMaxRecurringWeeks());
        recurringWeeksField.setValue(4);
        recurringWeeksField.setVisible(false);
        recurringWeeksField.setStepButtonsVisible(true);

        waitlistCheckbox = new Checkbox(getTranslation("appointment.add.to.waitlist"));
        waitlistCheckbox.setVisible(presenter.isWaitlistEnabled());

        form.add(ownerSelect, petSelect);
        form.add(typeSelect, vetSelect);
        form.add(vetSpecialtiesInfo);
        form.add(datePicker, timeSelect);
        form.add(durationSelect);

        form.setColspan(reasonField, 2);
        form.add(reasonField);

        form.setColspan(notesField, 2);
        form.add(notesField);

        HorizontalLayout recurringLayout = new HorizontalLayout(recurringCheckbox, recurringWeeksField);
        recurringLayout.setAlignItems(FlexComponent.Alignment.BASELINE);
        form.setColspan(recurringLayout, 2);
        form.add(recurringLayout);

        form.setColspan(waitlistCheckbox, 2);
        form.add(waitlistCheckbox);

        Button bookButton = new Button(getTranslation("appointment.book.submit"), VaadinIcon.CHECK.create());
        bookButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        bookButton.addClickListener(e -> submitBooking());

        Button cancelButton = new Button(getTranslation("cancel"));
        cancelButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("appointments/calendar")));

        HorizontalLayout buttons = new HorizontalLayout(bookButton, cancelButton);
        buttons.setSpacing(true);

        formContainer.add(form, availabilityInfo, buttons);
        return formContainer;
    }

    private void onOwnerSelected(Owner owner) {
        if (owner != null) {
            List<Pet> pets = owner.getPets();
            petSelect.setItems(pets);
            petSelect.setEnabled(!pets.isEmpty());
            if (pets.size() == 1) {
                petSelect.setValue(pets.get(0));
            }
        } else {
            petSelect.clear();
            petSelect.setEnabled(false);
        }
    }

    private void onTypeSelected(AppointmentType type) {
        if (type != null) {
            durationSelect.setValue(type.getDefaultDurationMinutes());
        }
    }

    private void updateVetSpecialties(Vet vet) {
        vetSpecialtiesInfo.removeAll();
        if (vet != null && vet.getSpecialties() != null && !vet.getSpecialties().isEmpty()) {
            String specialties = vet.getSpecialties().stream()
                    .map(Specialty::getName)
                    .collect(Collectors.joining(", "));
            vetSpecialtiesInfo.add(new Span(getTranslation("appointment.vet.specialties") + ": " + specialties));
        }
    }

    private void updateAvailableSlots() {
        timeSelect.clear();
        timeSelect.setEnabled(false);
        availabilityInfo.removeAll();

        if (datePicker.getValue() == null || durationSelect.getValue() == null) {
            return;
        }

        LocalDate date = datePicker.getValue();
        int duration = durationSelect.getValue();
        Vet selectedVet = vetSelect.getValue();

        List<LocalTime> availableSlots;
        if (selectedVet != null) {
            availableSlots = presenter.getAvailableTimeSlots(selectedVet.getId(), date, duration);
            updateAvailabilityDisplay(availableSlots, selectedVet);
        } else {
            List<AppointmentService.AvailableSlot> allSlots = presenter.getAvailableSlotsAllVets(
                    date, duration, typeSelect.getValue());
            availableSlots = allSlots.stream()
                    .map(AppointmentService.AvailableSlot::getStartTime)
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());
            updateAvailabilityDisplayAllVets(allSlots);
        }

        if (!availableSlots.isEmpty()) {
            timeSelect.setItems(availableSlots);
            timeSelect.setEnabled(true);
        } else {
            availabilityInfo.add(createNoSlotsMessage());
        }
    }

    private void updateAvailabilityDisplay(List<LocalTime> slots, Vet vet) {
        availabilityInfo.removeAll();
        if (slots.isEmpty()) {
            availabilityInfo.add(createNoSlotsMessage());
        } else {
            H3 title = new H3(getTranslation("appointment.available.slots"));
            title.getStyle().set("margin", "0 0 10px 0");
            availabilityInfo.add(title);

            Div slotsContainer = new Div();
            slotsContainer.getStyle().set("display", "flex").set("flex-wrap", "wrap").set("gap", "8px");

            for (LocalTime slot : slots) {
                Button slotButton = new Button(slot.format(TIME_FORMATTER));
                slotButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
                slotButton.addClickListener(e -> timeSelect.setValue(slot));
                slotsContainer.add(slotButton);
            }

            availabilityInfo.add(slotsContainer);
        }
    }

    private void updateAvailabilityDisplayAllVets(List<AppointmentService.AvailableSlot> slots) {
        availabilityInfo.removeAll();
        if (slots.isEmpty()) {
            availabilityInfo.add(createNoSlotsMessage());
        } else {
            H3 title = new H3(getTranslation("appointment.available.slots.all.vets"));
            title.getStyle().set("margin", "0 0 10px 0");
            availabilityInfo.add(title);

            Div slotsContainer = new Div();
            slotsContainer.getStyle().set("display", "flex").set("flex-wrap", "wrap").set("gap", "8px");

            int displayCount = Math.min(slots.size(), 20);
            for (int i = 0; i < displayCount; i++) {
                AppointmentService.AvailableSlot slot = slots.get(i);
                Button slotButton = new Button(slot.getStartTime().format(TIME_FORMATTER)
                        + " - Dr. " + slot.getVet().getLastName());
                slotButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
                slotButton.addClickListener(e -> {
                    vetSelect.setValue(slot.getVet());
                    timeSelect.setValue(slot.getStartTime());
                });
                slotsContainer.add(slotButton);
            }

            if (slots.size() > 20) {
                Span more = new Span("+" + (slots.size() - 20) + " " + getTranslation("appointment.more.slots"));
                more.getStyle().set("color", "#666").set("font-size", "0.9em");
                slotsContainer.add(more);
            }

            availabilityInfo.add(slotsContainer);
        }
    }

    private Div createNoSlotsMessage() {
        Div message = new Div();
        message.getStyle().set("color", "#e74c3c").set("padding", "10px");
        message.setText(getTranslation("appointment.no.slots.available"));
        if (presenter.isWaitlistEnabled()) {
            Span waitlistHint = new Span(" " + getTranslation("appointment.waitlist.hint"));
            waitlistHint.getStyle().set("color", "#666");
            message.add(waitlistHint);
        }
        return message;
    }

    private void submitBooking() {
        if (!validateForm()) {
            return;
        }

        try {
            Pet pet = petSelect.getValue();
            Vet vet = vetSelect.getValue();
            LocalDate date = datePicker.getValue();
            LocalTime time = timeSelect.getValue();
            int duration = durationSelect.getValue();
            AppointmentType type = typeSelect.getValue();
            String reason = reasonField.getValue();
            String notes = notesField.getValue();

            if (vet == null) {
                List<AppointmentService.AvailableSlot> slots = presenter.getAvailableSlotsAllVets(
                        date, duration, type);
                if (!slots.isEmpty()) {
                    AppointmentService.AvailableSlot firstAvailable = slots.stream()
                            .filter(s -> s.getStartTime().equals(time))
                            .findFirst()
                            .orElse(slots.get(0));
                    vet = firstAvailable.getVet();
                } else {
                    Notification.show(getTranslation("appointment.no.vet.available"), 3000,
                            Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return;
                }
            }

            if (recurringCheckbox.getValue()) {
                int weeks = recurringWeeksField.getValue();
                List<Appointment> appointments = presenter.bookRecurringAppointments(
                        pet, vet, date, time, duration, type, reason, notes, weeks);
                Notification.show(getTranslation("appointment.recurring.success", appointments.size()),
                        5000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } else {
                Appointment appointment = presenter.bookAppointment(
                        pet, vet, date, time, duration, type, reason, notes,
                        waitlistCheckbox.getValue());

                String message = appointment.getStatus().name().equals("WAITLISTED")
                        ? getTranslation("appointment.waitlisted.success")
                        : getTranslation("appointment.booked.success");
                Notification.show(message, 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }

            getUI().ifPresent(ui -> ui.navigate("appointments/calendar"));

        } catch (Exception e) {
            Notification.show(e.getMessage(), 5000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private boolean validateForm() {
        List<String> errors = new ArrayList<>();

        if (ownerSelect.isEmpty()) {
            errors.add(getTranslation("appointment.error.owner.required"));
        }
        if (petSelect.isEmpty()) {
            errors.add(getTranslation("appointment.error.pet.required"));
        }
        if (typeSelect.isEmpty()) {
            errors.add(getTranslation("appointment.error.type.required"));
        }
        if (datePicker.isEmpty()) {
            errors.add(getTranslation("appointment.error.date.required"));
        }
        if (timeSelect.isEmpty()) {
            errors.add(getTranslation("appointment.error.time.required"));
        }
        if (reasonField.isEmpty()) {
            errors.add(getTranslation("appointment.error.reason.required"));
        }

        if (!errors.isEmpty()) {
            Notification.show(String.join("\n", errors), 5000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return false;
        }

        return true;
    }

}
