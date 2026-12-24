package com.gridiron.exchange.account.service;

import com.gridiron.exchange.account.model.Group;
import com.gridiron.exchange.account.model.GroupMembership;
import com.gridiron.exchange.account.model.Invite;
import com.gridiron.exchange.account.model.User;
import java.util.List;
import java.util.UUID;

public interface AccountService {

  /**
   * Creates a user profile for a Cognito subject, or returns the existing one — called by whatever
   * signs a new Cognito user up, which may retry, so this must be idempotent on {@code
   * cognitoSubjectId}.
   *
   * @throws DuplicateEmailException if {@code email} is already registered to a different subject
   */
  User registerUser(String cognitoSubjectId, String email, String displayName);

  /**
   * @throws UserNotFoundException if no user exists with that id
   */
  User getUser(UUID userId);

  /**
   * Creates a group (league) and makes {@code ownerId} its first member with role {@code OWNER}.
   *
   * @throws UserNotFoundException if {@code ownerId} doesn't exist
   */
  Group createGroup(UUID ownerId, String name);

  /**
   * @throws GroupNotFoundException if no group exists with that id
   */
  List<GroupMembership> listMembers(UUID groupId);

  /** Every group a user belongs to, as that user's membership rows. */
  List<GroupMembership> listMemberships(UUID userId);

  /**
   * Invites {@code invitedEmail} to a group on behalf of {@code invitedByUserId}.
   *
   * @throws GroupNotFoundException if {@code groupId} doesn't exist
   * @throws NotGroupMemberException if {@code invitedByUserId} isn't a member of that group
   */
  Invite createInvite(UUID groupId, UUID invitedByUserId, String invitedEmail);

  /**
   * Accepts an invite on behalf of {@code userId}, creating their membership. Idempotent: if {@code
   * userId} is already a member of the invite's group, this returns the existing membership without
   * re-resolving the invite.
   *
   * @throws InviteNotFoundException if no invite matches {@code token}
   * @throws IllegalStateException if the invite is already resolved and {@code userId} isn't yet a
   *     member (e.g. someone else already accepted it, or it was declined)
   */
  GroupMembership acceptInvite(String token, UUID userId);

  /**
   * @throws InviteNotFoundException if no invite matches {@code token}
   * @throws IllegalStateException if the invite is already resolved
   */
  void declineInvite(String token);
}
