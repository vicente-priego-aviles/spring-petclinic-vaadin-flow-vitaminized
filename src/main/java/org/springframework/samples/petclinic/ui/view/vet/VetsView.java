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
package org.springframework.samples.petclinic.ui.view.vet;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.samples.petclinic.backend.vet.Specialty;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.ui.view.MainContentLayout;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

/**
 * Vaadin Flow view component displaying the veterinary clinic's staff directory.
 * 
 * <p>This view presents a list of all veterinarians working at the clinic, showing
 * their names and medical specialties. It serves as a public-facing directory that
 * helps pet owners identify which veterinarian might be best suited for their pet's
 * specific medical needs (e.g., a vet specializing in surgery for a pet requiring
 * an operation).</p>
 * 
 * <p>The view follows the MVP (Model-View-Presenter) pattern, delegating all business
 * logic and data retrieval to {@link VetsPresenter}. This separation ensures the view
 * remains focused on UI rendering and user interaction handling.</p>
 * 
 * <h2>Routing</h2>
 * <p>This view is accessible at the "/vets" URL path and is rendered within the
 * {@link MainContentLayout}, which provides the application's consistent navigation
 * header and footer.</p>
 * 
 * <h2>Internationalization</h2>
 * <p>All user-visible text is retrieved via {@code getTranslation()} to support
 * multiple languages. Translation keys used: "veterinarians", "name", "specialties", "none".</p>
 * 
 * <h2>UI Components</h2>
 * <ul>
 *   <li>H2 title: Page heading displaying "Veterinarians"</li>
 *   <li>Grid: Tabular display of veterinarian records with name and specialties columns</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see VetsPresenter
 * @see Vet
 * @see MainContentLayout
 */
@Route(value = "vets", layout = MainContentLayout.class)
public class VetsView extends VerticalLayout {

    /**
     * The presenter handling business logic for this view.
     * Manages data retrieval and transformation.
     */
    private final VetsPresenter presenter;

    /**
     * Grid component displaying the list of veterinarians.
     * Configured with columns for name and specialties.
     */
    private final Grid<Vet> vetsGrid;

    /**
     * Constructs the veterinarians view with its presenter dependency.
     * 
     * <p>Initializes the UI layout with a title and data grid. The grid is configured
     * with two columns: one for the veterinarian's full name and another for their
     * specialties (displayed as a comma-separated list or "none" if no specialties).</p>
     * 
     * <p>The presenter-view relationship is established immediately to ensure the
     * presenter can push data to this view when {@link #onAttach(AttachEvent)} triggers
     * data loading.</p>
     * 
     * @param presenter the presenter managing business logic for this view; injected by Spring
     */
    VetsView(VetsPresenter presenter) {
        this.presenter = presenter;

        // Establish bidirectional presenter-view relationship for MVP pattern
        presenter.setView(this);

        setSizeFull();

        H2 title = new H2(getTranslation("veterinarians"));

        vetsGrid = new Grid<>();
        // Display full name by concatenating first and last name
        vetsGrid.addColumn(vet -> vet.getFirstName() + " " + vet.getLastName())
                .setHeader(getTranslation("name"));
        // Display specialties as comma-separated list, or "none" for general practitioners
        vetsGrid.addColumn(vet -> vet.getSpecialties().isEmpty()
                ? getTranslation("none")
                : vet.getSpecialties().stream().map(Specialty::getName)
                        .collect(Collectors.joining(", ")))
                .setHeader(getTranslation("specialties"));

        add(title, vetsGrid);
    }

    /**
     * Populates the grid with veterinarian data.
     * 
     * <p>This method is called by the presenter after retrieving and sorting
     * the veterinarian list from the repository. It updates the grid's data
     * provider, triggering a UI refresh to display the new data.</p>
     * 
     * @param vets the list of veterinarians to display; should be pre-sorted by the presenter
     */
    public void show(List<Vet> vets) {
        vetsGrid.setItems(vets);
    }

    /**
     * Lifecycle callback invoked when the view is attached to the UI.
     * 
     * <p>Triggers data loading through the presenter when the view becomes visible.
     * This ensures fresh data is displayed each time the user navigates to this view,
     * reflecting any changes to the veterinarian roster since the last visit.</p>
     * 
     * @param attachEvent the attach event containing information about the UI attachment
     */
    @Override
    protected void onAttach(AttachEvent attachEvent) {
        presenter.loadVets();
    }

}
