/**
 * REST controllers, request/response DTOs, and exception handlers. Depends only on {@code service}
 * — never calls a repository or messaging class directly, and never returns a JPA entity straight
 * off a controller method.
 */
package com.gridiron.exchange.ledger.controller;
