package com.gridiron.exchange.account.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.account.model.Group;
import com.gridiron.exchange.account.model.GroupMembership;
import com.gridiron.exchange.account.model.GroupRole;
import com.gridiron.exchange.account.model.User;
import com.gridiron.exchange.account.service.AccountService;
import com.gridiron.exchange.account.service.DuplicateEmailException;
import com.gridiron.exchange.account.service.NotGroupMemberException;
import com.gridiron.exchange.account.service.UserNotFoundException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

  @Autowired private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @MockitoBean private AccountService accountService;

  @Test
  void registerUserReturns201WithTheCreatedUser() throws Exception {
    User user = new User("sub-1", "alice@example.com", "Alice");
    when(accountService.registerUser("sub-1", "alice@example.com", "Alice")).thenReturn(user);

    mockMvc
        .perform(
            post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new RegisterUserRequest("sub-1", "alice@example.com", "Alice"))))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.email").value("alice@example.com"))
        .andExpect(jsonPath("$.displayName").value("Alice"));
  }

  @Test
  void registerUserReturns409WhenEmailIsTaken() throws Exception {
    when(accountService.registerUser(any(), any(), any()))
        .thenThrow(new DuplicateEmailException("alice@example.com"));

    mockMvc
        .perform(
            post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new RegisterUserRequest("sub-2", "alice@example.com", "Alice Two"))))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
  }

  @Test
  void registerUserReturns400WhenRequestFailsValidation() throws Exception {
    mockMvc
        .perform(
            post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new RegisterUserRequest("", "not-an-email", ""))))
        .andExpect(status().isBadRequest());
  }

  @Test
  void getUserReturns404WhenUserDoesNotExist() throws Exception {
    UUID userId = UUID.randomUUID();
    when(accountService.getUser(userId)).thenThrow(new UserNotFoundException(userId));

    mockMvc
        .perform(get("/users/{userId}", userId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
  }

  @Test
  void createGroupReturns201WithTheCreatedGroup() throws Exception {
    UUID ownerId = UUID.randomUUID();
    Group group = new Group("Dynasty League", ownerId);
    when(accountService.createGroup(eq(ownerId), eq("Dynasty League"))).thenReturn(group);

    mockMvc
        .perform(
            post("/users/{ownerId}/groups", ownerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreateGroupRequest("Dynasty League"))))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Dynasty League"))
        .andExpect(jsonPath("$.ownerId").value(ownerId.toString()));
  }

  @Test
  void listMembersReturnsTheRoster() throws Exception {
    UUID groupId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    when(accountService.listMembers(groupId))
        .thenReturn(List.of(new GroupMembership(groupId, userId, GroupRole.OWNER)));

    mockMvc
        .perform(get("/groups/{groupId}/members", groupId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].userId").value(userId.toString()))
        .andExpect(jsonPath("$[0].role").value("OWNER"));
  }

  @Test
  void createInviteReturns403WhenInviterIsNotAMember() throws Exception {
    UUID groupId = UUID.randomUUID();
    UUID inviterId = UUID.randomUUID();
    when(accountService.createInvite(eq(groupId), eq(inviterId), any()))
        .thenThrow(new NotGroupMemberException(inviterId, groupId));

    mockMvc
        .perform(
            post("/groups/{groupId}/invites", groupId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new CreateInviteRequest(inviterId, "bob@example.com"))))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("NOT_GROUP_MEMBER"));
  }

  @Test
  void acceptInviteReturns200WithTheNewMembership() throws Exception {
    UUID groupId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    when(accountService.acceptInvite(eq("tok-1"), eq(userId)))
        .thenReturn(new GroupMembership(groupId, userId, GroupRole.MEMBER));

    mockMvc
        .perform(
            post("/invites/{token}/accept", "tok-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new AcceptInviteRequest(userId))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.groupId").value(groupId.toString()))
        .andExpect(jsonPath("$.role").value("MEMBER"));
  }

  @Test
  void declineInviteReturns204() throws Exception {
    mockMvc.perform(post("/invites/{token}/decline", "tok-1")).andExpect(status().isNoContent());
  }
}
