package org.springframework.samples.petclinic.owner.db;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.Indexed;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

/**
 * Cassandra entity representing an Owner in table {@code petclinic_owner}.
 */
@Table(OwnerEntity.OWNER_TABLE)
public record OwnerEntity(
		@PrimaryKey Integer id,
		@Column("first_name") String firstName,
		@Indexed("petclinic_idx_ownername") @Column("last_name") String lastName,
		String address,
		String city,
		String telephone) {

	public static final String OWNER_TABLE = "petclinic_owner";

}
