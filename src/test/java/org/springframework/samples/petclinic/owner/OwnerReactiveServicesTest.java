package org.springframework.samples.petclinic.owner;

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
import org.springframework.samples.petclinic.owner.db.OwnerEntity;
import org.springframework.samples.petclinic.owner.db.OwnerReactiveRepository;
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
class OwnerReactiveServicesTest {

	@Mock
	private OwnerReactiveRepository ownerRepository;

	@Mock
	private PetReactiveRepository petRepository;

	@Mock
	private PetTypeReactiveRepository petTypeRepository;

	@Mock
	private VisitReactiveRepository visitRepository;

	private IdGenerator idGenerator;

	private OwnerReactiveServices ownerServices;

	@BeforeEach
	void setUp() {
		this.idGenerator = new IdGenerator();
		this.ownerServices = new OwnerReactiveServices(
				this.ownerRepository,
				this.petRepository,
				this.petTypeRepository,
				this.visitRepository,
				this.idGenerator);
	}

	@Test
	void shouldCreateOwnerWithGeneratedId() {
		Owner input = new Owner(null, "George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023", List.of());
		OwnerEntity saved = new OwnerEntity(1, "George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023");
		given(this.ownerRepository.save(any(OwnerEntity.class))).willReturn(Mono.just(saved));

		StepVerifier.create(this.ownerServices.createOwner(input))
				.expectNextMatches(owner -> owner.id().equals(1) && "George".equals(owner.firstName()))
				.verifyComplete();
	}

	@Test
	void shouldFindOwnerByIdWithPopulatedPetsAndVisits() {
		OwnerEntity owner = new OwnerEntity(1, "George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023");
		PetEntity pet = new PetEntity(new PetKey(1, 10), 1, "cat", "Leo", LocalDate.of(2010, 9, 7));
		VisitEntity visit = new VisitEntity(new VisitKey(10, 100), LocalDate.of(2013, 1, 1), "rabies shot");

		given(this.ownerRepository.findById(1)).willReturn(Mono.just(owner));
		given(this.petTypeRepository.findAll()).willReturn(Flux.just(new PetTypeEntity(1, "cat")));
		given(this.petRepository.findByIdOwnerId(1)).willReturn(Flux.just(pet));
		given(this.visitRepository.findByIdPetId(10)).willReturn(Flux.just(visit));

		StepVerifier.create(this.ownerServices.findOwnerById(1))
				.expectNextMatches(result -> result.id().equals(1)
						&& result.pets().size() == 1
						&& result.pets().getFirst().name().equals("Leo")
						&& result.pets().getFirst().type().name().equals("cat")
						&& result.pets().getFirst().visits().size() == 1
						&& result.pets().getFirst().visits().getFirst().description().equals("rabies shot"))
				.verifyComplete();
	}

	@Test
	void shouldFilterOwnersByLastNamePrefixCaseInsensitive() {
		OwnerEntity davis = new OwnerEntity(2, "Betty", "Davis", "638 Cardinal Ave.", "Sun Prairie", "6085551749");
		OwnerEntity franklin = new OwnerEntity(1, "George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023");

		given(this.petTypeRepository.findAll()).willReturn(Flux.empty());
		given(this.ownerRepository.findAll()).willReturn(Flux.just(franklin, davis));
		given(this.petRepository.findByIdOwnerId(2)).willReturn(Flux.empty());

		StepVerifier.create(this.ownerServices.findOwnersByName("dav"))
				.expectNextMatches(owner -> owner.id().equals(2) && "Davis".equals(owner.lastName()))
				.verifyComplete();
	}

	@Test
	void shouldCascadeDeletePetsAndVisitsWhenDeletingOwner() {
		PetEntity pet = new PetEntity(new PetKey(1, 10), 1, "cat", "Leo", LocalDate.of(2010, 9, 7));
		VisitEntity visit = new VisitEntity(new VisitKey(10, 100), LocalDate.of(2013, 1, 1), "rabies shot");

		given(this.petRepository.findByIdOwnerId(1)).willReturn(Flux.just(pet));
		given(this.visitRepository.findByIdPetId(10)).willReturn(Flux.just(visit));
		given(this.visitRepository.delete(visit)).willReturn(Mono.empty());
		given(this.petRepository.delete(pet)).willReturn(Mono.empty());
		given(this.ownerRepository.deleteById(1)).willReturn(Mono.empty());

		StepVerifier.create(this.ownerServices.deleteOwner(1))
				.verifyComplete();

		verify(this.visitRepository).delete(visit);
		verify(this.petRepository).delete(pet);
		verify(this.ownerRepository).deleteById(1);
	}

}
