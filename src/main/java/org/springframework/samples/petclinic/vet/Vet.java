package org.springframework.samples.petclinic.vet;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;

/**
 * REST representation of a Veterinarian.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Vet(
		Integer id,
		@NotBlank String firstName,
		@NotBlank String lastName,
		List<VetSpecialty> specialties) {

	public Vet {
		specialties = (specialties != null) ? List.copyOf(specialties) : List.of();
	}

	public Vet withId(Integer newId) {
		return new Vet(newId, this.firstName, this.lastName, this.specialties);
	}

}
