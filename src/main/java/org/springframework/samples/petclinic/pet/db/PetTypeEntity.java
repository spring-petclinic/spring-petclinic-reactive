package org.springframework.samples.petclinic.pet.db;

import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

/**
 * Cassandra entity representing a Pet Type in table {@code petclinic_pet_type}.
 */
@Table(PetTypeEntity.PET_TYPE_TABLE)
public record PetTypeEntity(@PrimaryKey Integer id, String name) {

	public static final String PET_TYPE_TABLE = "petclinic_pet_type";

}
