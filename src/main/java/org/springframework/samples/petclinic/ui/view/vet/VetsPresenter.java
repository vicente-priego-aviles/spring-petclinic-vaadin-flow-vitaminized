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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import org.springframework.samples.petclinic.backend.vet.Vet;
import org.springframework.samples.petclinic.backend.vet.VetRepository;

/**
 * Presenter component for the veterinarians list view, implementing the MVP (Model-View-Presenter) pattern.
 * 
 * <p>This presenter acts as the intermediary between the {@link VetsView} (UI layer) and the
 * {@link VetRepository} (data layer), handling all business logic related to displaying
 * the clinic's veterinary staff. It encapsulates data retrieval and transformation logic,
 * keeping the view focused solely on UI concerns.</p>
 * 
 * <p>In the PetClinic domain, veterinarians are the medical professionals who provide
 * care for pets. Each veterinarian may have one or more specialties (e.g., radiology,
 * surgery, dentistry) that determine the types of cases they handle. This presenter
 * loads and prepares the veterinarian data for display in the clinic's staff directory.</p>
 * 
 * <h2>Scope and Lifecycle</h2>
 * <p>The presenter is annotated with {@link RouteScope}, meaning a new instance is created
 * for each navigation to the vets route and destroyed when navigating away. This ensures
 * fresh data on each visit while avoiding memory leaks from long-lived instances.</p>
 * 
 * <h2>MVP Pattern Benefits</h2>
 * <ul>
 *   <li>Testability: Business logic can be unit tested without UI dependencies</li>
 *   <li>Separation of concerns: View handles only rendering, presenter handles logic</li>
 *   <li>Maintainability: Changes to data handling don't affect UI code</li>
 * </ul>
 * 
 * @author PetClinic Contributors
 * @see VetsView
 * @see VetRepository
 * @see Vet
 */
@SpringComponent
@RouteScope
public class VetsPresenter {

    /**
     * Repository for accessing veterinarian data from the database.
     * Injected via constructor for immutability and testability.
     */
    private final VetRepository vetRepository;

    /**
     * Reference to the associated view for pushing data updates.
     * Set via {@link #setView(VetsView)} when the view is constructed.
     */
    private VetsView view;

    /**
     * Constructs a new VetsPresenter with the required repository dependency.
     * 
     * <p>Uses constructor injection (preferred over field injection) to ensure
     * the repository is available immediately and to facilitate unit testing
     * with mock repositories.</p>
     * 
     * @param vetRepository the repository for accessing veterinarian data; must not be null
     */
    VetsPresenter(VetRepository vetRepository) {
        this.vetRepository = vetRepository;
    }

    /**
     * Associates this presenter with its view.
     * 
     * <p>This method establishes the presenter-view relationship, enabling the presenter
     * to push data to the view. It should be called by the view during its construction,
     * before any data loading operations are triggered.</p>
     * 
     * @param view the VetsView instance to associate with this presenter
     */
    public void setView(VetsView view) {
        this.view = view;
    }

    /**
     * Loads all veterinarians from the database and displays them in the view.
     * 
     * <p>This method retrieves the complete list of veterinarians from the repository,
     * sorts them alphabetically by name (first name, then last name) for consistent
     * display order, and passes the sorted list to the view for rendering.</p>
     * 
     * <p>The sorting is performed in-memory rather than in the database query because:
     * <ul>
     *   <li>The veterinarian list is typically small (clinic staff)</li>
     *   <li>The repository method is cached, so we avoid cache invalidation complexity</li>
     *   <li>It provides flexibility for different sort orders without query changes</li>
     * </ul>
     * </p>
     * 
     * <p>This method is typically called from {@link VetsView#onAttach(com.vaadin.flow.component.AttachEvent)}
     * to load data when the view becomes visible.</p>
     */
    public void loadVets() {
        List<Vet> vets = new ArrayList<>(vetRepository.findAll());

        // Sort alphabetically by full name for consistent, user-friendly display order
        Collections.sort(vets,
                Comparator.comparing(Vet::getFirstName).thenComparing(Vet::getLastName));

        view.show(vets);
    }

}
