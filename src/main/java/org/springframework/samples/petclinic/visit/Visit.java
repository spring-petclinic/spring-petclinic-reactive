package org.springframework.samples.petclinic.visit;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * REST representation of a Visit.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Visit(
		Integer id,
		@NotNull @JsonFormat(pattern = "yyyy-MM-dd") LocalDate date,
		@NotBlank String description,
		Integer petId,
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY) PetRef pet) {

	public Visit {
		if (petId == null && pet != null) {
			petId = pet.id();
		}
	}

	public Visit(Integer id, LocalDate date, String description, Integer petId) {
		this(id, date, description, petId, null);
	}

	public Visit withId(Integer newId) {
		return new Visit(newId, this.date, this.description, this.petId, null);
	}

	public Visit withPetId(Integer newPetId) {
		return new Visit(this.id, this.date, this.description, newPetId, null);
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record PetRef(Integer id) {
	}

}
