package com.gridiron.exchange.account.model;

/** Lifecycle of a group invite. Terminal states are {@code ACCEPTED} and {@code DECLINED}. */
public enum InviteStatus {
  PENDING,
  ACCEPTED,
  DECLINED
}
