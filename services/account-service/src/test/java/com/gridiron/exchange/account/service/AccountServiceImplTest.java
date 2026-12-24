package com.gridiron.exchange.account.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gridiron.exchange.account.model.Group;
import com.gridiron.exchange.account.model.GroupMembership;
import com.gridiron.exchange.account.model.GroupRole;
import com.gridiron.exchange.account.model.Invite;
import com.gridiron.exchange.account.model.InviteStatus;
import com.gridiron.exchange.account.model.User;
import com.gridiron.exchange.account.repository.GroupMembershipRepository;
import com.gridiron.exchange.account.repository.GroupRepository;
import com.gridiron.exchange.account.repository.InviteRepository;
import com.gridiron.exchange.account.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

  @Mock private UserRepository userRepository;
  @Mock private GroupRepository groupRepository;
  @Mock private GroupMembershipRepository groupMembershipRepository;
  @Mock private InviteRepository inviteRepository;

  private AccountServiceImpl accountService;

  @BeforeEach
  void setUp() {
    accountService =
        new AccountServiceImpl(
            userRepository, groupRepository, groupMembershipRepository, inviteRepository);
  }

  @Test
  void registerUserCreatesANewUserWhenSubjectIsUnknown() {
    when(userRepository.findByCognitoSubjectId("sub-1")).thenReturn(Optional.empty());
    when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User user = accountService.registerUser("sub-1", "alice@example.com", "Alice");

    assertThat(user.getCognitoSubjectId()).isEqualTo("sub-1");
    assertThat(user.getEmail()).isEqualTo("alice@example.com");
  }

  @Test
  void registerUserIsIdempotentForAKnownSubject() {
    User existing = new User("sub-1", "alice@example.com", "Alice");
    when(userRepository.findByCognitoSubjectId("sub-1")).thenReturn(Optional.of(existing));

    User user = accountService.registerUser("sub-1", "alice@example.com", "Alice");

    assertThat(user).isSameAs(existing);
    verify(userRepository, never()).save(any());
  }

  @Test
  void registerUserRejectsAnEmailAlreadyTakenByAnotherSubject() {
    when(userRepository.findByCognitoSubjectId("sub-2")).thenReturn(Optional.empty());
    when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

    assertThatThrownBy(() -> accountService.registerUser("sub-2", "alice@example.com", "Alice Two"))
        .isInstanceOf(DuplicateEmailException.class);

    verify(userRepository, never()).save(any());
  }

  @Test
  void getUserThrowsWhenUserDoesNotExist() {
    UUID userId = UUID.randomUUID();
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> accountService.getUser(userId))
        .isInstanceOf(UserNotFoundException.class);
  }

  @Test
  void createGroupAddsTheOwnerAsAMember() {
    UUID ownerId = UUID.randomUUID();
    when(userRepository.existsById(ownerId)).thenReturn(true);
    when(groupRepository.save(any(Group.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Group group = accountService.createGroup(ownerId, "Dynasty League");

    assertThat(group.getName()).isEqualTo("Dynasty League");
    assertThat(group.getOwnerId()).isEqualTo(ownerId);
    verify(groupMembershipRepository)
        .save(
            org.mockito.ArgumentMatchers.argThat(membership ->
                membership.getGroupId().equals(group.getId())
                    && membership.getUserId().equals(ownerId)
                    && membership.getRole() == GroupRole.OWNER));
  }

  @Test
  void createGroupThrowsWhenOwnerDoesNotExist() {
    UUID ownerId = UUID.randomUUID();
    when(userRepository.existsById(ownerId)).thenReturn(false);

    assertThatThrownBy(() -> accountService.createGroup(ownerId, "Dynasty League"))
        .isInstanceOf(UserNotFoundException.class);

    verify(groupRepository, never()).save(any());
  }

  @Test
  void listMembersThrowsWhenGroupDoesNotExist() {
    UUID groupId = UUID.randomUUID();
    when(groupRepository.existsById(groupId)).thenReturn(false);

    assertThatThrownBy(() -> accountService.listMembers(groupId))
        .isInstanceOf(GroupNotFoundException.class);
  }

  @Test
  void listMembersReturnsTheGroupsRoster() {
    UUID groupId = UUID.randomUUID();
    GroupMembership membership = new GroupMembership(groupId, UUID.randomUUID(), GroupRole.MEMBER);
    when(groupRepository.existsById(groupId)).thenReturn(true);
    when(groupMembershipRepository.findByGroupId(groupId)).thenReturn(List.of(membership));

    List<GroupMembership> members = accountService.listMembers(groupId);

    assertThat(members).containsExactly(membership);
  }

  @Test
  void createInviteThrowsWhenGroupDoesNotExist() {
    UUID groupId = UUID.randomUUID();
    when(groupRepository.existsById(groupId)).thenReturn(false);

    assertThatThrownBy(
            () -> accountService.createInvite(groupId, UUID.randomUUID(), "bob@example.com"))
        .isInstanceOf(GroupNotFoundException.class);
  }

  @Test
  void createInviteThrowsWhenInviterIsNotAMember() {
    UUID groupId = UUID.randomUUID();
    UUID inviterId = UUID.randomUUID();
    when(groupRepository.existsById(groupId)).thenReturn(true);
    when(groupMembershipRepository.existsByGroupIdAndUserId(groupId, inviterId)).thenReturn(false);

    assertThatThrownBy(() -> accountService.createInvite(groupId, inviterId, "bob@example.com"))
        .isInstanceOf(NotGroupMemberException.class);

    verify(inviteRepository, never()).save(any());
  }

  @Test
  void createInviteSucceedsWhenInviterIsAMember() {
    UUID groupId = UUID.randomUUID();
    UUID inviterId = UUID.randomUUID();
    when(groupRepository.existsById(groupId)).thenReturn(true);
    when(groupMembershipRepository.existsByGroupIdAndUserId(groupId, inviterId)).thenReturn(true);
    when(inviteRepository.save(any(Invite.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Invite invite = accountService.createInvite(groupId, inviterId, "bob@example.com");

    assertThat(invite.getGroupId()).isEqualTo(groupId);
    assertThat(invite.getInvitedByUserId()).isEqualTo(inviterId);
    assertThat(invite.getInvitedEmail()).isEqualTo("bob@example.com");
    assertThat(invite.getStatus()).isEqualTo(InviteStatus.PENDING);
  }

  @Test
  void acceptInviteThrowsWhenTokenDoesNotExist() {
    when(inviteRepository.findByToken("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> accountService.acceptInvite("missing", UUID.randomUUID()))
        .isInstanceOf(InviteNotFoundException.class);
  }

  @Test
  void acceptInviteCreatesAMembershipAndResolvesTheInvite() {
    UUID groupId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    Invite invite = new Invite(groupId, "bob@example.com", UUID.randomUUID());
    when(inviteRepository.findByToken(invite.getToken())).thenReturn(Optional.of(invite));
    when(groupMembershipRepository.findByGroupIdAndUserId(groupId, userId))
        .thenReturn(Optional.empty());
    when(groupMembershipRepository.save(any(GroupMembership.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    GroupMembership membership = accountService.acceptInvite(invite.getToken(), userId);

    assertThat(membership.getGroupId()).isEqualTo(groupId);
    assertThat(membership.getUserId()).isEqualTo(userId);
    assertThat(membership.getRole()).isEqualTo(GroupRole.MEMBER);
    assertThat(invite.getStatus()).isEqualTo(InviteStatus.ACCEPTED);
  }

  @Test
  void acceptInviteIsANoOpWhenUserIsAlreadyAMember() {
    UUID groupId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    Invite invite = new Invite(groupId, "bob@example.com", UUID.randomUUID());
    GroupMembership existingMembership = new GroupMembership(groupId, userId, GroupRole.MEMBER);
    when(inviteRepository.findByToken(invite.getToken())).thenReturn(Optional.of(invite));
    when(groupMembershipRepository.findByGroupIdAndUserId(groupId, userId))
        .thenReturn(Optional.of(existingMembership));

    GroupMembership membership = accountService.acceptInvite(invite.getToken(), userId);

    assertThat(membership).isSameAs(existingMembership);
    assertThat(invite.getStatus()).isEqualTo(InviteStatus.PENDING);
    verify(groupMembershipRepository, never()).save(any());
  }

  @Test
  void acceptInviteThrowsWhenInviteAlreadyResolvedAndUserIsNotAMember() {
    UUID groupId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    Invite invite = new Invite(groupId, "bob@example.com", UUID.randomUUID());
    invite.decline();
    when(inviteRepository.findByToken(invite.getToken())).thenReturn(Optional.of(invite));
    when(groupMembershipRepository.findByGroupIdAndUserId(groupId, userId))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> accountService.acceptInvite(invite.getToken(), userId))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void declineInviteThrowsWhenTokenDoesNotExist() {
    when(inviteRepository.findByToken("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> accountService.declineInvite("missing"))
        .isInstanceOf(InviteNotFoundException.class);
  }

  @Test
  void declineInviteResolvesAPendingInvite() {
    Invite invite = new Invite(UUID.randomUUID(), "bob@example.com", UUID.randomUUID());
    when(inviteRepository.findByToken(invite.getToken())).thenReturn(Optional.of(invite));

    accountService.declineInvite(invite.getToken());

    assertThat(invite.getStatus()).isEqualTo(InviteStatus.DECLINED);
  }
}
