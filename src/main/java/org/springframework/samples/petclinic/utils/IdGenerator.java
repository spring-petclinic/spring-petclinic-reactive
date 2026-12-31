package org.springframework.samples.petclinic.utils;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

/**
 * Generates positive sequential integer identifiers for Cassandra entities so the REST API
 * remains fully compatible with the {@code spring-petclinic-angular} numeric-ID contract.
 */
@Component
public class IdGenerator {

	private final AtomicInteger ownerSequence = new AtomicInteger(0);

	private final AtomicInteger petSequence = new AtomicInteger(0);

	private final AtomicInteger petTypeSequence = new AtomicInteger(0);

	private final AtomicInteger vetSequence = new AtomicInteger(0);

	private final AtomicInteger specialtySequence = new AtomicInteger(0);

	private final AtomicInteger visitSequence = new AtomicInteger(0);

	public int nextOwnerId() {
		return this.ownerSequence.incrementAndGet();
	}

	public int nextPetId() {
		return this.petSequence.incrementAndGet();
	}

	public int nextPetTypeId() {
		return this.petTypeSequence.incrementAndGet();
	}

	public int nextVetId() {
		return this.vetSequence.incrementAndGet();
	}

	public int nextSpecialtyId() {
		return this.specialtySequence.incrementAndGet();
	}

	public int nextVisitId() {
		return this.visitSequence.incrementAndGet();
	}

	public void syncOwnerMaxId(int maxId) {
		this.ownerSequence.accumulateAndGet(maxId, Math::max);
	}

	public void syncPetMaxId(int maxId) {
		this.petSequence.accumulateAndGet(maxId, Math::max);
	}

	public void syncPetTypeMaxId(int maxId) {
		this.petTypeSequence.accumulateAndGet(maxId, Math::max);
	}

	public void syncVetMaxId(int maxId) {
		this.vetSequence.accumulateAndGet(maxId, Math::max);
	}

	public void syncSpecialtyMaxId(int maxId) {
		this.specialtySequence.accumulateAndGet(maxId, Math::max);
	}

	public void syncVisitMaxId(int maxId) {
		this.visitSequence.accumulateAndGet(maxId, Math::max);
	}

}
