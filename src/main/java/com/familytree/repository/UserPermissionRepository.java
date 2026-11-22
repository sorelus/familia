package com.familytree.repository;

import com.familytree.model.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {
    List<UserPermission> findByUser_Id(Long userId);
    Optional<UserPermission> findByUser_IdAndPermissionType(Long userId, String permissionType);
    List<UserPermission> findByRootNodeId(Long rootNodeId);
}