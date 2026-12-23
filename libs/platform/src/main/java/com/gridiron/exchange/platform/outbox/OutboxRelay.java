package com.gridiron.exchange.platform.outbox;

/**
 * Polls a service's outbox table and publishes unpublished {@link OutboxMessage} rows to Kafka.
 * Delivery is at-least-once: a crash between publish and marking a row sent can republish it, so
 * every consumer must dedupe by event id regardless of this interface's behavior.
 */
public interface OutboxRelay {

  /**
   * Publishes all currently unpublished messages, marking each as published only after a successful
   * send.
   *
   * @return the number of messages published in this pass
   */
  int relayPending();
}
