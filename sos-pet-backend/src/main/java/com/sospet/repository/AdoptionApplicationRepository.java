package com.sospet.repository;

import com.sospet.model.AdoptionApplication;
import com.sospet.model.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdoptionApplicationRepository extends JpaRepository<AdoptionApplication, Long> {
    List<AdoptionApplication> findByAnimalId(Long animalId);
    List<AdoptionApplication> findByApplicantId(Long applicantId);
    List<AdoptionApplication> findByStatus(ApplicationStatus status);
    
    @Query("SELECT aa FROM AdoptionApplication aa WHERE aa.animal.owner.id = :ownerId")
    List<AdoptionApplication> findByAnimalOwnerId(@Param("ownerId") Long ownerId);
    
    @Query("SELECT aa FROM AdoptionApplication aa WHERE aa.applicant.id = :applicantId AND aa.animal.id = :animalId")
    List<AdoptionApplication> findByApplicantAndAnimal(@Param("applicantId") Long applicantId, 
                                                        @Param("animalId") Long animalId);
    
    @Query("SELECT COUNT(aa) FROM AdoptionApplication aa WHERE aa.animal.id = :animalId AND aa.status = 'PENDING'")
    Long countPendingByAnimalId(@Param("animalId") Long animalId);
}
