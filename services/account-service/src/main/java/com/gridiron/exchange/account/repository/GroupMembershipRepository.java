package com.gridiron.exchange.account.repository;

import com.gridiron.exchange.account.model.GroupMembership;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupMembershipRepository extends JpaRepository<GroupMembership, UUID> {

  List<GroupMembership> findByGroupId(UUID groupId);

  List<GroupMembership> findByUserId(UUID userId);

  Optional<GroupMembership> findByGroupIdAndUserId(UUID groupId, UUID userId);

  boolean existsByGroupIdAndUserId(UUID groupId, UUID userId);
}
