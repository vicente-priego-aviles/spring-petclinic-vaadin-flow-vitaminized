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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.beans.support.MutableSortDefinition;
import org.springframework.beans.support.PropertyComparator;
import org.springframework.core.style.ToStringCreator;
import org.springframework.samples.petclinic.backend.model.Person;

/**
 * JPA entity representing a pet owner in the veterinary clinic system.
 * 
 * <p>In the PetClinic domain model, an Owner is a client of the veterinary clinic
 * who brings their pets for medical care. Each owner can have multiple pets registered
 * under their account, and the clinic maintains their contact information for
 * appointment scheduling and medical record correspondence.</p>
 * 
 * <p>This entity extends {@link Person} to inherit common personal attributes
 * (firstName, lastName) and adds owner-specific contact details (address, city,
 * telephone) along with a bidirectional one-to-many relationship with {@link Pet}.</p>
 * 
 * <p>The entity is mapped to the "owners" database table and uses eager fetching
 * for pets to ensure pet data is always available when an owner is loaded,
 * which is essential for the clinic's workflow where owner and pet information
 * are typically displayed together.</p>
 * 
 * <h2>Validation Constraints</h2>
 * <ul>
 *   <li>Address, city, and telephone are required fields</li>
 *   <li>Telephone must contain only digits (max 10 digits)</li>
 * </ul>
 * 
 * <h2>Usage Example</h2>
 * <pre>{@code
 * Owner owner = new Owner();
 * owner.setFirstName("John");
 * owner.setLastName("Doe");
 * owner.setAddress("123 Main St");
 * owner.setCity("Springfield");
 * owner.setTelephone("5551234567");
 * 
 * Pet pet = new Pet();
 * pet.setName("Buddy");
 * owner.addPet(pet);
 * }</pre>
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @see Person
 * @see Pet
 * @see OwnerRepository
 */
@Entity
@Table(name = "owners")
public class Owner extends Person {

	/**
	 * The street address where the owner resides.
	 * Used for correspondence and home visit scheduling if needed.
	 */
	@Column(name = "address")
	@NotEmpty
	private String address;

	/**
	 * The city where the owner resides.
	 * Combined with address for complete location information.
	 */
	@Column(name = "city")
	@NotEmpty
	private String city;

	/**
	 * The owner's contact telephone number.
	 * Must contain only numeric digits (up to 10) for standardized storage.
	 * Used for appointment reminders and emergency contact.
	 */
	@Column(name = "telephone")
	@NotEmpty
	@Digits(fraction = 0, integer = 10)
	private String telephone;

	/**
	 * Collection of pets owned by this owner.
	 * Uses eager fetching since pet information is almost always needed
	 * when displaying owner details in the clinic's UI.
	 * CascadeType.ALL ensures pets are persisted/removed with their owner.
	 */
	@OneToMany(cascade = CascadeType.ALL, mappedBy = "owner", fetch = FetchType.EAGER)
	private Set<Pet> pets;

	public String getAddress() {
		return this.address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return this.city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getTelephone() {
		return this.telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	/**
	 * Returns the internal pet collection, initializing it if necessary.
	 * 
	 * <p>This method provides direct access to the underlying pet collection
	 * for internal manipulation. It uses lazy initialization to avoid
	 * NullPointerException when adding the first pet.</p>
	 * 
	 * @return the internal mutable set of pets, never null
	 */
	protected Set<Pet> getPetsInternal() {
		if (this.pets == null) {
			this.pets = new HashSet<>();
		}
		return this.pets;
	}

	/**
	 * Sets the internal pet collection directly.
	 * 
	 * <p>This method is primarily used by JPA for entity hydration.
	 * Application code should use {@link #addPet(Pet)} instead.</p>
	 * 
	 * @param pets the set of pets to associate with this owner
	 */
	protected void setPetsInternal(Set<Pet> pets) {
		this.pets = pets;
	}

	/**
	 * Returns an unmodifiable list of pets owned by this owner, sorted alphabetically by name.
	 * 
	 * <p>The returned list is a defensive copy sorted by pet name (case-insensitive,
	 * ascending order). This ensures consistent display order in the UI and prevents
	 * external modification of the internal pet collection.</p>
	 * 
	 * @return an unmodifiable list of pets sorted by name, never null but may be empty
	 */
	public List<Pet> getPets() {
		List<Pet> sortedPets = new ArrayList<>(getPetsInternal());
		PropertyComparator.sort(sortedPets, new MutableSortDefinition("name", true, true));
		return Collections.unmodifiableList(sortedPets);
	}

	/**
	 * Associates a pet with this owner.
	 * 
	 * <p>This method establishes the bidirectional relationship between owner and pet.
	 * New pets (not yet persisted) are added to the internal collection, while
	 * existing pets only have their owner reference updated. This distinction
	 * prevents duplicate entries when re-associating existing pets.</p>
	 * 
	 * @param pet the pet to add to this owner's collection; must not be null
	 */
	public void addPet(Pet pet) {
		// Only add to collection if pet is new to avoid duplicates during re-association
		if (pet.isNew()) {
			getPetsInternal().add(pet);
		}
		pet.setOwner(this);
	}

	/**
	 * Finds a pet by name among this owner's pets.
	 * 
	 * <p>Performs a case-insensitive search through all pets, including
	 * newly added pets that haven't been persisted yet.</p>
	 * 
	 * @param name the pet name to search for (case-insensitive)
	 * @return the matching pet, or {@code null} if no pet with the given name exists
	 */
	public Pet getPet(String name) {
		return getPet(name, false);
	}

	/**
	 * Finds a pet by name with optional filtering of new (unpersisted) pets.
	 * 
	 * <p>This overloaded method allows searching only among persisted pets,
	 * which is useful when validating pet names during creation to avoid
	 * conflicts with pets that are being added in the same transaction.</p>
	 * 
	 * @param name the pet name to search for (case-insensitive)
	 * @param ignoreNew if {@code true}, excludes pets that haven't been persisted yet
	 * @return the matching pet, or {@code null} if no matching pet is found
	 */
	public Pet getPet(String name, boolean ignoreNew) {
		name = name.toLowerCase();
		for (Pet pet : getPetsInternal()) {
			if (!ignoreNew || !pet.isNew()) {
				String compName = pet.getName();
				compName = compName.toLowerCase();
				if (compName.equals(name)) {
					return pet;
				}
			}
		}
		return null;
	}

	/**
	 * Returns a string representation of this owner for debugging purposes.
	 * 
	 * <p>Includes all relevant owner attributes: id, persistence state,
	 * name, and contact information. Useful for logging and debugging.</p>
	 * 
	 * @return a formatted string containing the owner's key attributes
	 */
	@Override
	public String toString() {
		return new ToStringCreator(this)

				.append("id", this.getId()).append("new", this.isNew())
				.append("lastName", this.getLastName())
				.append("firstName", this.getFirstName()).append("address", this.address)
				.append("city", this.city)
				.append("telephone", this.telephone).toString();
	}

}
