package com.gridiron.exchange.account.repository;

import com.gridiron.exchange.account.model.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

  Optional<User> findByCognitoSubjectId(String cognitoSubjectId);

  boolean existsByEmail(String email);
}
