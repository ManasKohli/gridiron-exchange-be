package com.gridiron.exchange.account.controller;

import com.gridiron.exchange.account.model.Group;
import com.gridiron.exchange.account.model.GroupMembership;
import com.gridiron.exchange.account.model.Invite;
import com.gridiron.exchange.account.model.User;
import com.gridiron.exchange.account.service.AccountService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * account-service's REST surface: registering a user profile, creating groups (leagues), and the
 * invite/accept/decline workflow for joining one. Everything here is synchronous — account-service
 * publishes no Kafka events (see docs/architecture.md).
 */
@RestController
public class AccountController {

  private final AccountService accountService;

  public AccountController(AccountService accountService) {
    this.accountService = accountService;
  }

  @PostMapping("/users")
  public ResponseEntity<UserResponse> registerUser(
      @Valid @RequestBody RegisterUserRequest request) {
    User user =
        accountService.registerUser(
            request.cognitoSubjectId(), request.email(), request.displayName());
    return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(user));
  }

  @GetMapping("/users/{userId}")
  public UserResponse getUser(@PathVariable UUID userId) {
    return UserResponse.from(accountService.getUser(userId));
  }

  @PostMapping("/users/{ownerId}/groups")
  public ResponseEntity<GroupResponse> createGroup(
      @PathVariable UUID ownerId, @Valid @RequestBody CreateGroupRequest request) {
    Group group = accountService.createGroup(ownerId, request.name());
    return ResponseEntity.status(HttpStatus.CREATED).body(GroupResponse.from(group));
  }

  @GetMapping("/groups/{groupId}/members")
  public List<GroupMembershipResponse> listMembers(@PathVariable UUID groupId) {
    return accountService.listMembers(groupId).stream().map(GroupMembershipResponse::from).toList();
  }

  @GetMapping("/users/{userId}/groups")
  public List<GroupMembershipResponse> listMemberships(@PathVariable UUID userId) {
    return accountService.listMemberships(userId).stream()
        .map(GroupMembershipResponse::from)
        .toList();
  }

  @PostMapping("/groups/{groupId}/invites")
  public ResponseEntity<InviteResponse> createInvite(
      @PathVariable UUID groupId, @Valid @RequestBody CreateInviteRequest request) {
    Invite invite =
        accountService.createInvite(groupId, request.invitedByUserId(), request.invitedEmail());
    return ResponseEntity.status(HttpStatus.CREATED).body(InviteResponse.from(invite));
  }

  @PostMapping("/invites/{token}/accept")
  public GroupMembershipResponse acceptInvite(
      @PathVariable String token, @Valid @RequestBody AcceptInviteRequest request) {
    GroupMembership membership = accountService.acceptInvite(token, request.userId());
    return GroupMembershipResponse.from(membership);
  }

  @PostMapping("/invites/{token}/decline")
  public ResponseEntity<Void> declineInvite(@PathVariable String token) {
    accountService.declineInvite(token);
    return ResponseEntity.noContent().build();
  }
}
