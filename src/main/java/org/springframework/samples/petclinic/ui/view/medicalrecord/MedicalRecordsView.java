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

import java.util.List;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.LocalDateRenderer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import org.springframework.samples.petclinic.backend.medicalrecord.MedicalRecord;
import org.springframework.samples.petclinic.backend.owner.Owner;
import org.springframework.samples.petclinic.backend.owner.Pet;
import org.springframework.samples.petclinic.ui.view.MainContentLayout;
import org.springframework.samples.petclinic.ui.view.owner.OwnerDetailsView;

/**
 * Vaadin Flow view component displaying medical records for a specific pet.
 * 
 * <p>This view presents a list of all medical records for a pet, showing
 * record dates, diagnoses, treatments, and the attending veterinarian.
 * It allows navigation to add new medical records and view record details.</p>
 * 
 * <p>The view follows the MVP pattern, delegating all business logic and
 * data retrieval to {@link MedicalRecordsPresenter}.</p>
 * 
 * <h2>Routing</h2>
 * <p>This view is accessible at the "/owners/{ownerId}/pets/{petId}/medical-records" URL path.</p>
 * 
 * @author PetClinic Contributors
 * @see MedicalRecordsPresenter
 * @see MedicalRecord
 */
@Route(value = "owners/:ownerId([0-9]+)/pets/:petId([0-9]+)/medical-records", layout = MainContentLayout.class)
public class MedicalRecordsView extends VerticalLayout implements BeforeEnterObserver {

    private static final String OWNER_ID_ROUTE_PARAM = "ownerId";
    private static final String PET_ID_ROUTE_PARAM = "petId";

    private final MedicalRecordsPresenter presenter;
    private final Grid<MedicalRecord> recordsGrid;
    private final H2 title;
    private final Span petInfo;
    private final Span recordCount;

    /**
     * Constructs the medical records view with its presenter dependency.
     * 
     * @param presenter the presenter managing business logic for this view
     */
    MedicalRecordsView(MedicalRecordsPresenter presenter) {
        this.presenter = presenter;
        presenter.setView(this);

        setSizeFull();

        title = new H2(getTranslation("medicalRecords"));
        petInfo = new Span();
        recordCount = new Span();

        H3 petHeader = new H3(getTranslation("pet"));
        VerticalLayout petInfoLayout = new VerticalLayout(petHeader, petInfo);
        petInfoLayout.setPadding(false);
        petInfoLayout.setSpacing(false);

        recordsGrid = new Grid<>();
        recordsGrid.addColumn(new LocalDateRenderer<>(MedicalRecord::getRecordDate, "yyyy-MM-dd"))
                .setHeader(getTranslation("date"))
                .setSortable(true);
        recordsGrid.addColumn(record -> record.getVet().getFirstName() + " " + record.getVet().getLastName())
                .setHeader(getTranslation("veterinarian"))
                .setSortable(true);
        recordsGrid.addColumn(MedicalRecord::getDiagnosis)
                .setHeader(getTranslation("diagnosis"))
                .setFlexGrow(2);
        recordsGrid.addColumn(MedicalRecord::getTreatment)
                .setHeader(getTranslation("treatment"))
                .setFlexGrow(2);
        recordsGrid.addColumn(MedicalRecord::getPrescribedMedication)
                .setHeader(getTranslation("prescribedMedication"));
        recordsGrid.addColumn(new LocalDateRenderer<>(MedicalRecord::getFollowUpDate, "yyyy-MM-dd"))
                .setHeader(getTranslation("followUpDate"));

        recordsGrid.setWidthFull();
        recordsGrid.setAllRowsVisible(true);

        Button addRecordButton = new Button(getTranslation("addMedicalRecord"));
        addRecordButton.addClickListener(e -> {
            RouteParam ownerIdParam = new RouteParam(OWNER_ID_ROUTE_PARAM,
                    presenter.getOwner().getId().toString());
            RouteParam petIdParam = new RouteParam(PET_ID_ROUTE_PARAM,
                    presenter.getPet().getId().toString());
            UI.getCurrent().navigate(MedicalRecordFormView.class,
                    new RouteParameters(ownerIdParam, petIdParam));
        });

        Button backButton = new Button(getTranslation("backToOwner"));
        backButton.addClickListener(e -> {
            UI.getCurrent().navigate(OwnerDetailsView.class,
                    new RouteParameters(OWNER_ID_ROUTE_PARAM, presenter.getOwner().getId().toString()));
        });

        HorizontalLayout buttonBar = new HorizontalLayout(addRecordButton, backButton);

        add(title, petInfoLayout, recordCount, recordsGrid, buttonBar);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Integer ownerId = event.getRouteParameters().getInteger(OWNER_ID_ROUTE_PARAM).orElse(null);
        Integer petId = event.getRouteParameters().getInteger(PET_ID_ROUTE_PARAM).orElse(null);
        presenter.init(ownerId, petId);
    }

    /**
     * Populates the view with pet and medical record data.
     * 
     * @param owner the pet's owner
     * @param pet the pet whose records are being displayed
     * @param records the list of medical records for the pet
     * @param count the total number of medical records
     */
    public void show(Owner owner, Pet pet, List<MedicalRecord> records, int count) {
        petInfo.setText(pet.getName() + " (" + pet.getType().getName() + ") - " 
                + getTranslation("owner") + ": " + owner.getFirstName() + " " + owner.getLastName());
        recordCount.setText(getTranslation("totalRecords") + ": " + count);
        recordsGrid.setItems(records);
    }

}
