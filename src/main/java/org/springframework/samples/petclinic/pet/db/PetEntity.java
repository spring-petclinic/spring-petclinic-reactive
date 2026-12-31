package org.springframework.samples.petclinic.pet.db;

import java.time.LocalDate;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

/**
 * Cassandra entity representing a Pet in table {@code petclinic_pet_by_owner}.
 */
@Table(PetEntity.PET_TABLE)
public record PetEntity(
		@PrimaryKey PetKey id,
		@Column("pet_type_id") Integer petTypeId,
		@Column("pet_type_name") String petTypeName,
		String name,
		@Column("birth_date") LocalDate birthDate) {

	public static final String PET_TABLE = "petclinic_pet_by_owner";

	public Integer ownerId() {
		return this.id.ownerId();
	}

	public Integer petId() {
		return this.id.petId();
	}

}
