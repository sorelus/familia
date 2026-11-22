package com.familytree.repository;

import com.familytree.model.FamilyLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FamilyLinkRepository extends JpaRepository<FamilyLink, Long> {
    List<FamilyLink> findAllByMother_Id(Long motherId);
    List<FamilyLink> findAllByChild_Id(Long childId);
}