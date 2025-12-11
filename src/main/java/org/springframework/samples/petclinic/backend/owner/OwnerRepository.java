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
package org.springframework.samples.petclinic.backend.owner;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Data repository for {@link Owner} domain objects providing data access operations
 * for the veterinary clinic's client management system.
 * 
 * <p>This repository serves as the data access layer for pet owners in the PetClinic application.
 * It provides CRUD operations and specialized queries for searching and retrieving owner records
 * along with their associated pets. The repository is essential for the clinic's daily operations,
 * enabling staff to quickly locate client records during appointments and phone inquiries.</p>
 * 
 * <p>The interface extends Spring Data's base {@link Repository} interface rather than
 * {@link org.springframework.data.jpa.repository.JpaRepository} to explicitly declare
 * only the methods needed by the application, following the interface segregation principle.</p>
 * 
 * <h2>Query Optimization</h2>
 * <p>Several methods use custom JPQL queries with LEFT JOIN FETCH to eagerly load associated
 * pets in a single database query, avoiding the N+1 query problem when displaying owner
 * details with their pets in the UI.</p>
 * 
 * <h2>Transaction Management</h2>
 * <p>All read operations are marked with {@code @Transactional(readOnly = true)} to optimize
 * database performance by allowing the persistence provider to apply read-only optimizations
 * and skip dirty checking.</p>
 * 
 * <h2>Usage Example</h2>
 * <pre>{@code
 * // Search for owners by last name with pagination
 * Page<Owner> owners = ownerRepository.findByLastName("Smith", PageRequest.of(0, 10));
 * 
 * // Get total count for pagination UI
 * int totalCount = ownerRepository.countByLastName("Smith");
 * 
 * // Retrieve a specific owner with their pets
 * Owner owner = ownerRepository.findById(1);
 * }</pre>
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @see Owner
 * @see Pet
 * @see org.springframework.data.repository.Repository
 */
public interface OwnerRepository extends Repository<Owner, Integer> {

    /**
     * Searches for owners whose last name starts with the given prefix.
     * 
     * <p>This method supports the clinic's primary owner lookup workflow, where staff
     * typically search by last name when a client calls or arrives for an appointment.
     * The prefix matching (LIKE 'lastName%') allows finding owners even with partial
     * name input, improving usability.</p>
     * 
     * <p>The query uses LEFT JOIN to include pets in the result set, ensuring that
     * pet information is available without additional queries. DISTINCT is used to
     * prevent duplicate owner records when an owner has multiple pets.</p>
     * 
     * @param lastName the last name prefix to search for (case-sensitive); 
     *                 an empty string returns all owners
     * @param pageable pagination information including page number, size, and optional sorting
     * @return a page of owners matching the search criteria, with their pets loaded;
     *         returns an empty page if no matches are found
     */
    @Query("SELECT DISTINCT owner FROM Owner owner left join  owner.pets WHERE owner.lastName LIKE :lastName% ")
    @Transactional(readOnly = true)
    Page<Owner> findByLastName(@Param("lastName") String lastName, Pageable pageable);

    /**
     * Counts the total number of owners whose last name starts with the given prefix.
     * 
     * <p>This method is used in conjunction with {@link #findByLastName(String, Pageable)}
     * to support pagination in the UI. It provides the total count needed to calculate
     * the number of pages and display pagination controls.</p>
     * 
     * @param lastName the last name prefix to search for (case-sensitive);
     *                 an empty string counts all owners
     * @return the total number of owners matching the search criteria
     */
    @Query("SELECT COUNT(owner) FROM Owner owner WHERE owner.lastName LIKE :lastName% ")
    @Transactional(readOnly = true)
    int countByLastName(@Param("lastName") String lastName);

    /**
     * Retrieves an owner by their unique identifier, including their pets.
     * 
     * <p>This method is used when displaying the owner details page, where complete
     * information about the owner and all their registered pets is required.
     * The LEFT JOIN FETCH ensures pets are loaded in the same query, avoiding
     * lazy loading issues when accessing pets outside the transaction.</p>
     * 
     * @param id the unique identifier of the owner to retrieve
     * @return the owner with the specified ID and their pets loaded,
     *         or {@code null} if no owner exists with the given ID
     */
    @Query("SELECT owner FROM Owner owner left join fetch owner.pets WHERE owner.id =:id")
    @Transactional(readOnly = true)
    Owner findById(@Param("id") Integer id);

    /**
     * Persists an owner to the database, either inserting a new record or updating an existing one.
     * 
     * <p>This method handles both new owner registration and updates to existing owner records.
     * Due to the {@link jakarta.persistence.CascadeType#ALL} setting on the Owner-Pet relationship,
     * any new or modified pets in the owner's collection will also be persisted.</p>
     * 
     * <p>The method delegates to the underlying JPA EntityManager's merge/persist operations
     * based on whether the entity is new (determined by the presence of an ID).</p>
     * 
     * @param owner the owner entity to save; must not be {@code null}
     */
    void save(Owner owner);

    /**
     * Retrieves all owners from the database with pagination support.
     * 
     * <p>This method is useful for administrative views that need to display
     * or export the complete client list. Pagination prevents memory issues
     * when dealing with large numbers of owners.</p>
     * 
     * @param pageable pagination information including page number, size, and optional sorting
     * @return a page of all owners in the system
     */
    @Query("SELECT owner FROM Owner owner")
    @Transactional(readOnly = true)
    Page<Owner> findAll(Pageable pageable);

}
