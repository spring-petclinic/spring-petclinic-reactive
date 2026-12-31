package org.springframework.samples.petclinic.vet.db;

import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

/**
 * Cassandra entity representing a Vet Specialty in table {@code petclinic_specialty}.
 */
@Table(SpecialtyEntity.SPECIALTY_TABLE)
public record SpecialtyEntity(@PrimaryKey Integer id, String name) {

	public static final String SPECIALTY_TABLE = "petclinic_specialty";

}
