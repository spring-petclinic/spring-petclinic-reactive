package org.springframework.samples.petclinic.pet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.pet.db.PetEntity;
import org.springframework.samples.petclinic.pet.db.PetKey;
import org.springframework.samples.petclinic.pet.db.PetReactiveRepository;
import org.springframework.samples.petclinic.pet.db.PetTypeEntity;
import org.springframework.samples.petclinic.pet.db.PetTypeReactiveRepository;
import org.springframework.samples.petclinic.utils.IdGenerator;
import org.springframework.samples.petclinic.visit.db.VisitEntity;
import org.springframework.samples.petclinic.visit.db.VisitKey;
import org.springframework.samples.petclinic.visit.db.VisitReactiveRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class PetReactiveServicesTest {

	@Mock
	private PetReactiveRepository petRepository;

	@Mock
	private PetTypeReactiveRepository petTypeRepository;

	@Mock
	private VisitReactiveRepository visitRepository;

	private PetReactiveServices petServices;

	@BeforeEach
	void setUp() {
		this.petServices = new PetReactiveServices(
				this.petRepository,
				this.petTypeRepository,
				this.visitRepository,
				new IdGenerator());
	}

	@Test
	void shouldPreserveOwnerIdWhenUpdatingPetWithoutOwnerId() {
		PetEntity existing = new PetEntity(new PetKey(5, 10), 1, "cat", "Leo", LocalDate.of(2010, 9, 7));
		PetEntity updated = new PetEntity(new PetKey(5, 10), 1, "cat", "Leo Jr", LocalDate.of(2010, 9, 7));
		Pet payload = new Pet(10, "Leo Jr", LocalDate.of(2010, 9, 7), new PetType(1, "cat"), null, List.of());

		given(this.petRepository.findByIdPetId(10)).willReturn(Mono.just(existing));
		given(this.petTypeRepository.findById(1)).willReturn(Mono.just(new PetTypeEntity(1, "cat")));
		given(this.petRepository.save(any(PetEntity.class))).willReturn(Mono.just(updated));
		given(this.petTypeRepository.findAll()).willReturn(Flux.just(new PetTypeEntity(1, "cat")));
		given(this.visitRepository.findByIdPetId(10)).willReturn(Flux.empty());

		StepVerifier.create(this.petServices.updatePet(10, payload))
				.expectNextMatches(pet -> pet.ownerId().equals(5) && "Leo Jr".equals(pet.name()))
				.verifyComplete();
	}

	@Test
	void shouldDeleteOldKeyWhenReassigningPetToAnotherOwner() {
		PetEntity existing = new PetEntity(new PetKey(5, 10), 1, "cat", "Leo", LocalDate.of(2010, 9, 7));
		PetEntity reassigned = new PetEntity(new PetKey(6, 10), 1, "cat", "Leo", LocalDate.of(2010, 9, 7));
		Pet payload = new Pet(10, "Leo", LocalDate.of(2010, 9, 7), new PetType(1, "cat"), 6, List.of());

		given(this.petRepository.findByIdPetId(10)).willReturn(Mono.just(existing));
		given(this.petTypeRepository.findById(1)).willReturn(Mono.just(new PetTypeEntity(1, "cat")));
		given(this.petRepository.save(any(PetEntity.class))).willReturn(Mono.just(reassigned));
		given(this.petRepository.delete(existing)).willReturn(Mono.empty());
		given(this.petTypeRepository.findAll()).willReturn(Flux.just(new PetTypeEntity(1, "cat")));
		given(this.visitRepository.findByIdPetId(10)).willReturn(Flux.empty());

		StepVerifier.create(this.petServices.updatePet(10, payload))
				.expectNextMatches(pet -> pet.ownerId().equals(6))
				.verifyComplete();

		verify(this.petRepository).delete(existing);
	}

	@Test
	void shouldReturnEmptyWhenUpdatingMissingPet() {
		Pet payload = new Pet(999, "Ghost", LocalDate.of(2020, 1, 1), new PetType(1, "cat"), 1, List.of());
		given(this.petRepository.findByIdPetId(999)).willReturn(Mono.empty());

		StepVerifier.create(this.petServices.updatePet(999, payload))
				.verifyComplete();
	}

	@Test
	void shouldDeleteVisitsAndPetReactively() {
		PetEntity existing = new PetEntity(new PetKey(5, 10), 1, "cat", "Leo", LocalDate.of(2010, 9, 7));
		VisitEntity visit = new VisitEntity(new VisitKey(10, 20), LocalDate.of(2024, 5, 1), "checkup");

		given(this.petRepository.findByIdPetId(10)).willReturn(Mono.just(existing));
		given(this.visitRepository.findByIdPetId(10)).willReturn(Flux.just(visit));
		given(this.visitRepository.delete(visit)).willReturn(Mono.empty());
		given(this.petRepository.delete(existing)).willReturn(Mono.empty());

		StepVerifier.create(this.petServices.deletePetById(10))
				.verifyComplete();

		verify(this.visitRepository).delete(visit);
		verify(this.petRepository).delete(existing);
	}

}
