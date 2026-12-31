package org.springframework.samples.petclinic.owner;

import java.util.List;

import org.springframework.samples.petclinic.pet.Pet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;

/**
 * REST representation of an Owner.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Owner(
		Integer id,
		@NotBlank String firstName,
		@NotBlank String lastName,
		@NotBlank String address,
		@NotBlank String city,
		@NotBlank String telephone,
		List<Pet> pets) {

	public Owner {
		pets = (pets != null) ? List.copyOf(pets) : List.of();
	}

	public Owner withId(Integer newId) {
		return new Owner(newId, this.firstName, this.lastName, this.address, this.city, this.telephone, this.pets);
	}

	public Owner withPets(List<Pet> newPets) {
		return new Owner(this.id, this.firstName, this.lastName, this.address, this.city, this.telephone, newPets);
	}

}
