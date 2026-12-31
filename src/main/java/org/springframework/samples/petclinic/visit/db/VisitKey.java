package org.springframework.samples.petclinic.visit.db;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Indexed;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

/**
 * Composite primary key for {@link VisitEntity} partitioned by pet and clustered by visit.
 */
@PrimaryKeyClass
public record VisitKey(
		@PrimaryKeyColumn(name = "pet_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED) Integer petId,
		@Indexed("petclinic_idx_visitid") @PrimaryKeyColumn(name = "visit_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED) Integer visitId) {

}
