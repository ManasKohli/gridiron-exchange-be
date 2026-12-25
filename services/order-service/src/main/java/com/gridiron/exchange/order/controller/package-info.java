/**
 * REST controllers, request/response DTOs, and exception handlers. Depends only on {@code service}
 * — never calls a repository or the ledger client directly, and never returns a JPA entity straight
 * off a controller method.
 */
package com.gridiron.exchange.order.controller;
