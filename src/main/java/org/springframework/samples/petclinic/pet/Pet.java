package org.springframework.samples.petclinic.pet;

import java.time.LocalDate;
import java.util.List;

import org.springframework.samples.petclinic.visit.Visit;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * REST representation of a Pet.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Pet(
		Integer id,
		@NotBlank String name,
		@NotNull @JsonFormat(pattern = "yyyy-MM-dd") LocalDate birthDate,
		@NotNull PetType type,
		Integer ownerId,
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY) OwnerRef owner,
		List<Visit> visits) {

	public Pet {
		visits = (visits != null) ? List.copyOf(visits) : List.of();
		if (ownerId == null && owner != null) {
			ownerId = owner.id();
		}
	}

	public Pet(Integer id, String name, LocalDate birthDate, PetType type, Integer ownerId, List<Visit> visits) {
		this(id, name, birthDate, type, ownerId, null, visits);
	}

	public Pet withId(Integer newId) {
		return new Pet(newId, this.name, this.birthDate, this.type, this.ownerId, null, this.visits);
	}

	public Pet withOwnerId(Integer newOwnerId) {
		return new Pet(this.id, this.name, this.birthDate, this.type, newOwnerId, null, this.visits);
	}

	public Pet withVisits(List<Visit> newVisits) {
		return new Pet(this.id, this.name, this.birthDate, this.type, this.ownerId, null, newVisits);
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record OwnerRef(Integer id) {
	}

}
