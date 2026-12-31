package org.springframework.samples.petclinic.visit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.utils.IdGenerator;
import org.springframework.samples.petclinic.visit.db.VisitEntity;
import org.springframework.samples.petclinic.visit.db.VisitKey;
import org.springframework.samples.petclinic.visit.db.VisitReactiveRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class VisitReactiveServicesTest {

	@Mock
	private VisitReactiveRepository visitRepository;

	private VisitReactiveServices visitServices;

	@BeforeEach
	void setUp() {
		this.visitServices = new VisitReactiveServices(this.visitRepository, new IdGenerator());
	}

	@Test
	void shouldPreservePetIdWhenUpdatingVisitWithoutPetId() {
		VisitEntity existing = new VisitEntity(new VisitKey(10, 20), LocalDate.of(2026, 4, 1), "checkup");
		VisitEntity updated = new VisitEntity(new VisitKey(10, 20), LocalDate.of(2026, 4, 1), "booster");
		Visit payload = new Visit(20, LocalDate.of(2026, 4, 1), "booster", null);

		given(this.visitRepository.findByIdVisitId(20)).willReturn(Mono.just(existing));
		given(this.visitRepository.save(any(VisitEntity.class))).willReturn(Mono.just(updated));

		StepVerifier.create(this.visitServices.updateVisit(20, payload))
				.expectNextMatches(visit -> visit.petId().equals(10) && "booster".equals(visit.description()))
				.verifyComplete();
	}

	@Test
	void shouldDeleteOldKeyWhenReassigningVisitToAnotherPet() {
		VisitEntity existing = new VisitEntity(new VisitKey(10, 20), LocalDate.of(2026, 4, 1), "checkup");
		VisitEntity reassigned = new VisitEntity(new VisitKey(11, 20), LocalDate.of(2026, 4, 1), "checkup");
		Visit payload = new Visit(20, LocalDate.of(2026, 4, 1), "checkup", 11);

		given(this.visitRepository.findByIdVisitId(20)).willReturn(Mono.just(existing));
		given(this.visitRepository.save(any(VisitEntity.class))).willReturn(Mono.just(reassigned));
		given(this.visitRepository.delete(existing)).willReturn(Mono.empty());

		StepVerifier.create(this.visitServices.updateVisit(20, payload))
				.expectNextMatches(visit -> visit.petId().equals(11))
				.verifyComplete();

		verify(this.visitRepository).delete(existing);
	}

	@Test
	void shouldReturnEmptyWhenUpdatingMissingVisit() {
		Visit payload = new Visit(999, LocalDate.of(2026, 4, 1), "ghost", 10);
		given(this.visitRepository.findByIdVisitId(999)).willReturn(Mono.empty());

		StepVerifier.create(this.visitServices.updateVisit(999, payload))
				.verifyComplete();
	}

}
