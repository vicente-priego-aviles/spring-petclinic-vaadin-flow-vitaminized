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
package org.springframework.samples.petclinic.ui.view.medicalrecord;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.renderer.LocalDateRenderer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import org.springframework.samples.petclinic.backend.medicalrecord.MedicalRecord;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.ui.util.FormUtil;
import org.springframework.samples.petclinic.ui.view.MainContentLayout;

/**
 * Vaadin Flow view component for creating and editing medical records.
 * 
 * <p>This view provides a form for entering medical record data including
 * diagnosis, treatment, prescribed medication, and follow-up information.
 * It validates input according to the business rules defined in the
 * {@link MedicalRecord} entity.</p>
 * 
 * <p>The view follows the MVP pattern, delegating all business logic and
 * data persistence to {@link MedicalRecordFormPresenter}.</p>
 * 
 * <h2>Routing</h2>
 * <p>This view is accessible at:
 * <ul>
 *   <li>"/owners/{ownerId}/pets/{petId}/medical-records/new" for creating new records</li>
 * </ul>
 * </p>
 * 
 * @author PetClinic Contributors
 * @see MedicalRecordFormPresenter
 * @see MedicalRecord
 */
@Route(value = "owners/:ownerId([0-9]+)/pets/:petId([0-9]+)/medical-records/new", layout = MainContentLayout.class)
public class MedicalRecordFormView extends VerticalLayout implements BeforeEnterObserver {

    private static final String OWNER_ID_ROUTE_PARAM = "ownerId";
    private static final String PET_ID_ROUTE_PARAM = "petId";

    private final MedicalRecordFormPresenter presenter;
    private final Binder<MedicalRecord> binder;
    private final Grid<MedicalRecord> previousRecordsGrid;

    private final TextField petNameField;
    private final TextField petBirthDateField;
    private final TextField petTypeField;
    private final TextField ownerField;

    /**
     * Constructs the medical record form view with its presenter dependency.
     * 
     * @param presenter the presenter managing business logic for this view
     */
    MedicalRecordFormView(MedicalRecordFormPresenter presenter) {
        this.presenter = presenter;
        presenter.setView(this);

        setWidthFull();

        binder = new BeanValidationBinder<>(MedicalRecord.class);

        // Pet information section (read-only)
        petNameField = new TextField(getTranslation("name"));
        petNameField.setReadOnly(true);

        petBirthDateField = new TextField(getTranslation("birthDate"));
        petBirthDateField.setReadOnly(true);

        petTypeField = new TextField(getTranslation("type"));
        petTypeField.setReadOnly(true);

        ownerField = new TextField(getTranslation("owner"));
        ownerField.setReadOnly(true);

        FormLayout petForm = new FormLayout(petNameField, petBirthDateField, petTypeField, ownerField);
        petForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("40em", 4));

        // Medical record form section
        DatePicker recordDatePicker = new DatePicker(getTranslation("recordDate"));
        recordDatePicker.setMax(LocalDate.now());
        binder.forField(recordDatePicker)
                .asRequired(getTranslation("recordDateRequired"))
                .bind(MedicalRecord::getRecordDate, MedicalRecord::setRecordDate);

        ComboBox<Vet> vetComboBox = new ComboBox<>(getTranslation("veterinarian"));
        vetComboBox.setItemLabelGenerator(vet -> vet.getFirstName() + " " + vet.getLastName());
        binder.forField(vetComboBox)
                .asRequired(getTranslation("veterinarianRequired"))
                .bind(MedicalRecord::getVet, MedicalRecord::setVet);

        TextArea diagnosisField = new TextArea(getTranslation("diagnosis"));
        diagnosisField.setMaxLength(500);
        diagnosisField.setWidthFull();
        diagnosisField.setHeight("100px");
        binder.forField(diagnosisField)
                .asRequired(getTranslation("diagnosisRequired"))
                .bind(MedicalRecord::getDiagnosis, MedicalRecord::setDiagnosis);

        TextArea treatmentField = new TextArea(getTranslation("treatment"));
        treatmentField.setMaxLength(1000);
        treatmentField.setWidthFull();
        treatmentField.setHeight("100px");
        binder.forField(treatmentField)
                .asRequired(getTranslation("treatmentRequired"))
                .bind(MedicalRecord::getTreatment, MedicalRecord::setTreatment);

        TextField medicationField = new TextField(getTranslation("prescribedMedication"));
        medicationField.setMaxLength(255);
        medicationField.setWidthFull();
        binder.forField(medicationField)
                .bind(MedicalRecord::getPrescribedMedication, MedicalRecord::setPrescribedMedication);

        DatePicker followUpDatePicker = new DatePicker(getTranslation("followUpDate"));
        binder.forField(followUpDatePicker)
                .withValidator(followUpDate -> {
                    if (followUpDate == null) {
                        return true;
                    }
                    LocalDate recordDate = recordDatePicker.getValue();
                    return recordDate == null || followUpDate.isAfter(recordDate);
                }, getTranslation("followUpDateMustBeAfterRecordDate"))
                .bind(MedicalRecord::getFollowUpDate, MedicalRecord::setFollowUpDate);

        TextArea notesField = new TextArea(getTranslation("notes"));
        notesField.setMaxLength(2000);
        notesField.setWidthFull();
        notesField.setHeight("150px");
        binder.forField(notesField)
                .bind(MedicalRecord::getNotes, MedicalRecord::setNotes);

        FormLayout recordForm = new FormLayout();
        recordForm.add(recordDatePicker, vetComboBox, diagnosisField, treatmentField,
                medicationField, followUpDatePicker, notesField);
        recordForm.setWidthFull();
        FormUtil.singleColumn(recordForm);

        // Buttons
        Button saveButton = new Button(getTranslation("saveMedicalRecord"));
        saveButton.addClickListener(e -> {
            try {
                binder.writeBean(presenter.getMedicalRecord());
                presenter.save();
            } catch (ValidationException ex) {
                // Validation errors are shown by the binder
            }
        });

        Button cancelButton = new Button(getTranslation("cancel"));
        cancelButton.addClickListener(e -> {
            navigateToMedicalRecords(presenter.getOwner().getId(), presenter.getPet().getId());
        });

        HorizontalLayout buttonBar = new HorizontalLayout(saveButton, cancelButton);

        // Previous records grid
        previousRecordsGrid = new Grid<>();
        previousRecordsGrid.addColumn(new LocalDateRenderer<>(MedicalRecord::getRecordDate, "yyyy-MM-dd"))
                .setHeader(getTranslation("date"));
        previousRecordsGrid.addColumn(MedicalRecord::getDiagnosis)
                .setHeader(getTranslation("diagnosis"));
        previousRecordsGrid.setAllRowsVisible(true);
        previousRecordsGrid.setWidthFull();

        VerticalLayout previousRecordsSection = new VerticalLayout(
                new H3(getTranslation("previousMedicalRecords")),
                previousRecordsGrid);

        add(new H2(getTranslation("newMedicalRecord")),
                new H3(getTranslation("pet")),
                petForm,
                recordForm,
                buttonBar,
                previousRecordsSection);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Integer ownerId = event.getRouteParameters().getInteger(OWNER_ID_ROUTE_PARAM).orElse(null);
        Integer petId = event.getRouteParameters().getInteger(PET_ID_ROUTE_PARAM).orElse(null);
        presenter.initNew(ownerId, petId);
    }

    /**
     * Populates the view with pet information and available veterinarians.
     * 
     * @param owner the pet's owner
     * @param pet the pet for which the record is being created
     * @param medicalRecord the medical record being edited
     * @param vets the collection of available veterinarians
     * @param previousRecords the list of previous medical records for the pet
     */
    public void show(Owner owner, Pet pet, MedicalRecord medicalRecord,
            Collection<Vet> vets, List<MedicalRecord> previousRecords) {
        petNameField.setValue(pet.getName());
        petBirthDateField.setValue(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(pet.getBirthDate()));
        petTypeField.setValue(pet.getType().getName());
        ownerField.setValue(owner.getFirstName() + " " + owner.getLastName());

        // Set vet items in the combo box (recordForm is at index 3)
        ComboBox<Vet> vetComboBox = (ComboBox<Vet>) ((FormLayout) getComponentAt(3))
                .getChildren()
                .filter(c -> c instanceof ComboBox)
                .findFirst()
                .orElse(null);
        if (vetComboBox != null) {
            vetComboBox.setItems(vets);
        }

        binder.readBean(medicalRecord);
        previousRecordsGrid.setItems(previousRecords);
    }

    /**
     * Navigates to the medical records list view.
     * 
     * @param ownerId the owner's ID
     * @param petId the pet's ID
     */
    public void navigateToMedicalRecords(Integer ownerId, Integer petId) {
        RouteParam ownerIdParam = new RouteParam(OWNER_ID_ROUTE_PARAM, ownerId.toString());
        RouteParam petIdParam = new RouteParam(PET_ID_ROUTE_PARAM, petId.toString());
        UI.getCurrent().navigate(MedicalRecordsView.class, new RouteParameters(ownerIdParam, petIdParam));
    }

}
