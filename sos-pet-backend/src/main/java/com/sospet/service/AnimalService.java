package com.sospet.service;

import com.sospet.dto.AnimalDTO;
import com.sospet.dto.UserDTO;
import com.sospet.exception.BusinessException;
import com.sospet.exception.ResourceNotFoundException;
import com.sospet.model.Animal;
import com.sospet.model.User;
import com.sospet.model.enums.AdoptionStatus;
import com.sospet.model.enums.AnimalType;
import com.sospet.repository.AdoptionApplicationRepository;
import com.sospet.repository.AnimalRepository;
import com.sospet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnimalService {
    
    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;
    private final AdoptionApplicationRepository applicationRepository;
    
    @Transactional
    public AnimalDTO.Response createAnimal(AnimalDTO.CreateRequest request) {
        User currentUser = getCurrentUser();
        
        // Validar se o usuário pode cadastrar animais
        if (!canManageAnimals(currentUser)) {
            throw new BusinessException("Usuário não autorizado a cadastrar animais");
        }
        
        Animal animal = Animal.builder()
                .name(request.getName())
                .type(request.getType())
                .breed(request.getBreed())
                .gender(request.getGender())
                .size(request.getSize())
                .color(request.getColor())
                .birthDate(request.getBirthDate())
                .approximateAge(request.getApproximateAge())
                .weight(request.getWeight())
                .adoptionStatus(AdoptionStatus.AVAILABLE)
                .description(request.getDescription())
                .history(request.getHistory())
                .vaccinated(request.getVaccinated())
                .vaccineInfo(request.getVaccineInfo())
                .neutered(request.getNeutered())
                .dewormed(request.getDewormed())
                .specialNeeds(request.getSpecialNeeds())
                .specialNeedsDescription(request.getSpecialNeedsDescription())
                .goodWithKids(request.getGoodWithKids())
                .goodWithDogs(request.getGoodWithDogs())
                .goodWithCats(request.getGoodWithCats())
                .photoUrl(request.getPhotoUrl())
                .additionalPhotos(request.getAdditionalPhotos())
                .location(request.getLocation())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .owner(currentUser)
                .active(true)
                .build();
        
        animal = animalRepository.save(animal);
        return toResponse(animal);
    }
    
    @Transactional(readOnly = true)
    public List<AnimalDTO.Response> getAllAnimals() {
        return animalRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<AnimalDTO.Response> getAvailableAnimals() {
        return animalRepository.findAvailableByStatus(AdoptionStatus.AVAILABLE).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<AnimalDTO.Response> getAnimalsByType(AnimalType type) {
        return animalRepository.findAvailableByType(type).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public AnimalDTO.Response getAnimalById(Long id) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal não encontrado"));
        return toResponse(animal);
    }
    
    @Transactional(readOnly = true)
    public List<AnimalDTO.Response> getMyAnimals() {
        User currentUser = getCurrentUser();
        return animalRepository.findByOwnerId(currentUser.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public AnimalDTO.Response updateAnimal(Long id, AnimalDTO.CreateRequest request) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal não encontrado"));
        
        User currentUser = getCurrentUser();
        if (!animal.getOwner().getId().equals(currentUser.getId()) && !isAdmin(currentUser)) {
            throw new BusinessException("Você não tem permissão para editar este animal");
        }
        
        // Atualizar campos
        animal.setName(request.getName());
        animal.setType(request.getType());
        animal.setBreed(request.getBreed());
        animal.setGender(request.getGender());
        animal.setSize(request.getSize());
        animal.setColor(request.getColor());
        animal.setBirthDate(request.getBirthDate());
        animal.setApproximateAge(request.getApproximateAge());
        animal.setWeight(request.getWeight());
        animal.setDescription(request.getDescription());
        animal.setHistory(request.getHistory());
        animal.setVaccinated(request.getVaccinated());
        animal.setVaccineInfo(request.getVaccineInfo());
        animal.setNeutered(request.getNeutered());
        animal.setDewormed(request.getDewormed());
        animal.setSpecialNeeds(request.getSpecialNeeds());
        animal.setSpecialNeedsDescription(request.getSpecialNeedsDescription());
        animal.setGoodWithKids(request.getGoodWithKids());
        animal.setGoodWithDogs(request.getGoodWithDogs());
        animal.setGoodWithCats(request.getGoodWithCats());
        animal.setPhotoUrl(request.getPhotoUrl());
        animal.setAdditionalPhotos(request.getAdditionalPhotos());
        animal.setLocation(request.getLocation());
        animal.setLatitude(request.getLatitude());
        animal.setLongitude(request.getLongitude());
        
        animal = animalRepository.save(animal);
        return toResponse(animal);
    }
    
    @Transactional
    public void deleteAnimal(Long id) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal não encontrado"));
        
        User currentUser = getCurrentUser();
        if (!animal.getOwner().getId().equals(currentUser.getId()) && !isAdmin(currentUser)) {
            throw new BusinessException("Você não tem permissão para excluir este animal");
        }
        
        animal.setActive(false);
        animalRepository.save(animal);
    }
    
    @Transactional
    public AnimalDTO.Response updateAdoptionStatus(Long id, AdoptionStatus status) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal não encontrado"));
        
        User currentUser = getCurrentUser();
        if (!animal.getOwner().getId().equals(currentUser.getId()) && !isAdmin(currentUser)) {
            throw new BusinessException("Você não tem permissão para alterar o status deste animal");
        }
        
        animal.setAdoptionStatus(status);
        animal = animalRepository.save(animal);
        return toResponse(animal);
    }
    
    private AnimalDTO.Response toResponse(Animal animal) {
        Long applicationCount = applicationRepository.countPendingByAnimalId(animal.getId());
        
        return AnimalDTO.Response.builder()
                .id(animal.getId())
                .name(animal.getName())
                .type(animal.getType())
                .breed(animal.getBreed())
                .gender(animal.getGender())
                .size(animal.getSize())
                .color(animal.getColor())
                .age(animal.calculateAge())
                .weight(animal.getWeight())
                .adoptionStatus(animal.getAdoptionStatus())
                .description(animal.getDescription())
                .history(animal.getHistory())
                .vaccinated(animal.getVaccinated())
                .vaccineInfo(animal.getVaccineInfo())
                .neutered(animal.getNeutered())
                .dewormed(animal.getDewormed())
                .specialNeeds(animal.getSpecialNeeds())
                .specialNeedsDescription(animal.getSpecialNeedsDescription())
                .goodWithKids(animal.getGoodWithKids())
                .goodWithDogs(animal.getGoodWithDogs())
                .goodWithCats(animal.getGoodWithCats())
                .photoUrl(animal.getPhotoUrl())
                .additionalPhotos(animal.getAdditionalPhotos())
                .location(animal.getLocation())
                .owner(toSimpleUserResponse(animal.getOwner()))
                .applicationCount(applicationCount)
                .build();
    }
    
    private UserDTO.SimpleResponse toSimpleUserResponse(User user) {
        return UserDTO.SimpleResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .city(user.getCity())
                .state(user.getState())
                .build();
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }
    
    private boolean canManageAnimals(User user) {
        return user.getRole().name().equals("SHELTER") || 
               user.getRole().name().equals("PROTECTOR") || 
               user.getRole().name().equals("ADMIN");
    }
    
    private boolean isAdmin(User user) {
        return user.getRole().name().equals("ADMIN");
    }
}