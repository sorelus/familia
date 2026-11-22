package com.familytree.repository;

import com.familytree.model.Marriage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MarriageRepository extends JpaRepository<Marriage, Long> {
    List<Marriage> findAllByPerson_id(Long husbandId);
    List<Marriage> findAllBySpouse_id(Long wifeId);
}