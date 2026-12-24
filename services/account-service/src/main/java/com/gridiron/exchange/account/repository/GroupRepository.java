package com.gridiron.exchange.account.repository;

import com.gridiron.exchange.account.model.Group;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<Group, UUID> {}
