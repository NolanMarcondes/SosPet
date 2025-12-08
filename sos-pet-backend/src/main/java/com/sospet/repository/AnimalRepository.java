package com.sospet.repository;

import com.sospet.model.Animal;
import com.sospet.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {
    List<Animal> findByAdoptionStatus(AdoptionStatus status);
    List<Animal> findByType(AnimalType type);
    List<Animal> findByActiveTrue();
    List<Animal> findByOwnerId(Long ownerId);
    
    @Query("SELECT a FROM Animal a WHERE a.adoptionStatus = :status AND a.active = true")
    List<Animal> findAvailableByStatus(@Param("status") AdoptionStatus status);
    
    @Query("SELECT a FROM Animal a WHERE a.type = :type AND a.adoptionStatus = 'AVAILABLE' AND a.active = true")
    List<Animal> findAvailableByType(@Param("type") AnimalType type);
    
    @Query("SELECT a FROM Animal a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Animal> searchByName(@Param("name") String name);
    
    @Query("SELECT a FROM Animal a WHERE a.size = :size AND a.adoptionStatus = 'AVAILABLE' AND a.active = true")
    List<Animal> findAvailableBySize(@Param("size") AnimalSize size);
}
