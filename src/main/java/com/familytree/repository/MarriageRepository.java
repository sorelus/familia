package com.familytree.repository;

import com.familytree.model.Marriage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MarriageRepository extends JpaRepository<Marriage, Long> {
    Optional<Marriage> findById(Long id);
    
    List<Marriage> findAllByPerson_id(Long personId);
    
    boolean existsByPerson_id(Long personId);
    
    List<Marriage> findAllBySpouse_id(Long spouseId);
}