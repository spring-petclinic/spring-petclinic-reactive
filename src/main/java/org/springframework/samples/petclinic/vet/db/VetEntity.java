package org.springframework.samples.petclinic.vet.db;

import java.util.Set;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.Indexed;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

/**
 * Cassandra entity representing a Veterinarian in table {@code petclinic_vet}.
 */
@Table(VetEntity.VET_TABLE)
public record VetEntity(
		@PrimaryKey Integer id,
		@Column("first_name") String firstName,
		@Indexed("petclinic_idx_vetname") @Column("last_name") String lastName,
		@Column("specialty_ids") Set<Integer> specialtyIds) {

	public static final String VET_TABLE = "petclinic_vet";

	public VetEntity {
		specialtyIds = (specialtyIds != null) ? Set.copyOf(specialtyIds) : Set.of();
	}

}
