package com.gridiron.exchange.portfolio.repository;

import com.gridiron.exchange.portfolio.model.PlayerPrice;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * {@code playerId} is the primary key — {@link #findById} for one player, {@link #findAllById} for
 * computing an account's holdings value across many players without N separate queries.
 */
public interface PlayerPriceRepository extends JpaRepository<PlayerPrice, String> {}
