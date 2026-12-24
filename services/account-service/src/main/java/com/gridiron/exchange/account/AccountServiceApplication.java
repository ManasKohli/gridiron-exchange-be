package com.gridiron.exchange.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * account-service owns user profiles, groups (leagues), and group invites. It never validates a JWT
 * itself — api-gateway terminates Cognito auth before a request reaches here.
 */
@SpringBootApplication
public class AccountServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(AccountServiceApplication.class, args);
  }
}
