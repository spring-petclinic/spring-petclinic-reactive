package org.springframework.samples.petclinic.pet.db;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Indexed;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

/**
 * Composite primary key for {@link PetEntity} partitioned by owner and clustered by pet.
 */
@PrimaryKeyClass
public record PetKey(
		@PrimaryKeyColumn(name = "owner_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED) Integer ownerId,
		@Indexed("petclinic_idx_petid") @PrimaryKeyColumn(name = "pet_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED) Integer petId) {

}
