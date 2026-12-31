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
		return this.visitRepository.findByIdVisitId(visitId)
				.flatMap(existing -> {
					Integer targetPetId = (visit.petId() != null) ? visit.petId() : existing.petId();
					boolean petChanged = !existing.petId().equals(targetPetId);
					Visit toSave = visit.withId(visitId).withPetId(targetPetId);
					return this.visitRepository.save(MappingUtils.mapVisitAsEntity(toSave))
							.flatMap(saved -> petChanged
									? this.visitRepository.delete(existing).thenReturn(saved)
									: Mono.just(saved));
				})
				.map(MappingUtils::mapEntityAsVisit);
	}

	public Mono<Void> deleteVisitById(Integer visitId) {
		return this.visitRepository.findByIdVisitId(visitId)
				.flatMap(this.visitRepository::delete);
	}

}
