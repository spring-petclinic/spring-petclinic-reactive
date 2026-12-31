package org.springframework.samples.petclinic.visit;

import java.util.Comparator;

import org.springframework.samples.petclinic.utils.IdGenerator;
import org.springframework.samples.petclinic.utils.MappingUtils;
import org.springframework.samples.petclinic.visit.db.VisitEntity;
import org.springframework.samples.petclinic.visit.db.VisitReactiveRepository;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive business service for Visits.
 */
@Service
public class VisitReactiveServices {

	private final VisitReactiveRepository visitRepository;

	private final IdGenerator idGenerator;

	public VisitReactiveServices(VisitReactiveRepository visitRepository, IdGenerator idGenerator) {
		this.visitRepository = visitRepository;
		this.idGenerator = idGenerator;
	}

	public Flux<Visit> findAllVisits() {
		return this.visitRepository.findAll()
				.sort(Comparator.comparing(VisitEntity::visitId))
				.map(MappingUtils::mapEntityAsVisit);
	}

	public Mono<Visit> findVisitById(Integer visitId) {
		return this.visitRepository.findByIdVisitId(visitId)
				.map(MappingUtils::mapEntityAsVisit);
	}

	public Mono<Visit> createVisit(Visit visit) {
		int id = (visit.id() != null) ? visit.id() : this.idGenerator.nextVisitId();
		Visit toSave = visit.withId(id);
		return this.visitRepository.save(MappingUtils.mapVisitAsEntity(toSave))
				.map(MappingUtils::mapEntityAsVisit);
	}

	public Mono<Visit> updateVisit(Integer visitId, Visit visit) {
		Mono<Integer> petIdMono = (visit.petId() != null)
				? Mono.just(visit.petId())
				: this.visitRepository.findByIdVisitId(visitId).map(VisitEntity::petId);

		return petIdMono
				.map(petId -> visit.withId(visitId).withPetId(petId))
				.flatMap(toSave -> this.visitRepository.save(MappingUtils.mapVisitAsEntity(toSave)))
				.map(MappingUtils::mapEntityAsVisit);
	}

	public Mono<Void> deleteVisitById(Integer visitId) {
		return this.visitRepository.findByIdVisitId(visitId)
				.flatMap(this.visitRepository::delete);
	}

}
