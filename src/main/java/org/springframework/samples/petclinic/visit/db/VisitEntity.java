package org.springframework.samples.petclinic.visit.db;

import java.time.LocalDate;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

/**
 * Cassandra entity representing a Visit in table {@code petclinic_visit_by_pet}.
 */
@Table(VisitEntity.VISIT_TABLE)
public record VisitEntity(
		@PrimaryKey VisitKey id,
		@Column("visit_date") LocalDate visitDate,
		String description) {

	public static final String VISIT_TABLE = "petclinic_visit_by_pet";

	public Integer petId() {
		return this.id.petId();
	}

	public Integer visitId() {
		return this.id.visitId();
	}

}
