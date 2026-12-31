package org.springframework.samples.petclinic.pet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;

/**
 * REST representation of a Pet Type.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PetType(Integer id, @NotBlank String name) {

	public PetType withId(Integer newId) {
		return new PetType(newId, this.name);
	}

}
