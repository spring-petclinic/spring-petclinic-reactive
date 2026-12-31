package org.springframework.samples.petclinic.vet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;

/**
 * REST representation of a Vet Specialty.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record VetSpecialty(Integer id, @NotBlank String name) {

	public VetSpecialty withId(Integer newId) {
		return new VetSpecialty(newId, this.name);
	}

}
