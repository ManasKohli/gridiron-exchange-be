package com.gridiron.exchange.account.service;

import com.gridiron.exchange.account.model.Group;
import com.gridiron.exchange.account.model.GroupMembership;
import com.gridiron.exchange.account.model.GroupRole;
import com.gridiron.exchange.account.model.Invite;
import com.gridiron.exchange.account.model.User;
import com.gridiron.exchange.account.repository.GroupMembershipRepository;
import com.gridiron.exchange.account.repository.GroupRepository;
import com.gridiron.exchange.account.repository.InviteRepository;
import com.gridiron.exchange.account.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountServiceImpl implements AccountService {

  private final UserRepository userRepository;
  private final GroupRepository groupRepository;
  private final GroupMembershipRepository groupMembershipRepository;
  private final InviteRepository inviteRepository;

  public AccountServiceImpl(
      UserRepository userRepository,
      GroupRepository groupRepository,
      GroupMembershipRepository groupMembershipRepository,
      InviteRepository inviteRepository) {
    this.userRepository = userRepository;
    this.groupRepository = groupRepository;
    this.groupMembershipRepository = groupMembershipRepository;
    this.inviteRepository = inviteRepository;
  }

  @Override
  @Transactional
  public User registerUser(String cognitoSubjectId, String email, String displayName) {
    Optional<User> existing = userRepository.findByCognitoSubjectId(cognitoSubjectId);
    if (existing.isPresent()) {
      return existing.get();
    }

    if (userRepository.existsByEmail(email)) {
      throw new DuplicateEmailException(email);
    }

    return userRepository.save(new User(cognitoSubjectId, email, displayName));
  }

  @Override
  @Transactional(readOnly = true)
  public User getUser(UUID userId) {
    return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
  }

  @Override
  @Transactional
  public Group createGroup(UUID ownerId, String name) {
    if (!userRepository.existsById(ownerId)) {
      throw new UserNotFoundException(ownerId);
    }

    Group group = groupRepository.save(new Group(name, ownerId));
    groupMembershipRepository.save(new GroupMembership(group.getId(), ownerId, GroupRole.OWNER));
    return group;
  }

  @Override
  @Transactional(readOnly = true)
  public List<GroupMembership> listMembers(UUID groupId) {
    if (!groupRepository.existsById(groupId)) {
      throw new GroupNotFoundException(groupId);
    }
    return groupMembershipRepository.findByGroupId(groupId);
  }

  @Override
  @Transactional(readOnly = true)
  public List<GroupMembership> listMemberships(UUID userId) {
    return groupMembershipRepository.findByUserId(userId);
  }

  @Override
  @Transactional
  public Invite createInvite(UUID groupId, UUID invitedByUserId, String invitedEmail) {
    if (!groupRepository.existsById(groupId)) {
      throw new GroupNotFoundException(groupId);
    }
    if (!groupMembershipRepository.existsByGroupIdAndUserId(groupId, invitedByUserId)) {
      throw new NotGroupMemberException(invitedByUserId, groupId);
    }

    return inviteRepository.save(new Invite(groupId, invitedEmail, invitedByUserId));
  }

  @Override
  @Transactional
  public GroupMembership acceptInvite(String token, UUID userId) {
    Invite invite =
        inviteRepository.findByToken(token).orElseThrow(() -> new InviteNotFoundException(token));

    Optional<GroupMembership> existing =
        groupMembershipRepository.findByGroupIdAndUserId(invite.getGroupId(), userId);
    if (existing.isPresent()) {
      // Already a member — a repeat accept (retry, double-click) is a safe no-op.
      return existing.get();
    }

    invite.accept();
    return groupMembershipRepository.save(
        new GroupMembership(invite.getGroupId(), userId, GroupRole.MEMBER));
  }

  @Override
  @Transactional
  public void declineInvite(String token) {
    Invite invite =
        inviteRepository.findByToken(token).orElseThrow(() -> new InviteNotFoundException(token));
    invite.decline();
  }
}
