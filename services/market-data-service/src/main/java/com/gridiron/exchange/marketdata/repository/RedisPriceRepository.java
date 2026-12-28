package com.gridiron.exchange.marketdata.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/**
 * Stores each player's last price as a JSON string under {@code price:<playerId>}. There is no
 * expiry — a price stays current until the next trade overwrites it, same as a row would in a SQL
 * table.
 */
@Repository
public class RedisPriceRepository implements PriceRepository {

  private static final String KEY_PREFIX = "price:";

  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;

  public RedisPriceRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  @Override
  public void save(PriceSnapshot snapshot) {
    redisTemplate.opsForValue().set(key(snapshot.playerId()), toJson(snapshot));
  }

  @Override
  public Optional<PriceSnapshot> findByPlayerId(String playerId) {
    String json = redisTemplate.opsForValue().get(key(playerId));
    return Optional.ofNullable(json).map(this::fromJson);
  }

  private String key(String playerId) {
    return KEY_PREFIX + playerId;
  }

  private String toJson(PriceSnapshot snapshot) {
    try {
      return objectMapper.writeValueAsString(snapshot);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to serialize " + snapshot, e);
    }
  }

  private PriceSnapshot fromJson(String json) {
    try {
      return objectMapper.readValue(json, PriceSnapshot.class);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to deserialize " + json, e);
    }
  }
}
