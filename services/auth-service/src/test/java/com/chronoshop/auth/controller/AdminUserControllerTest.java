package com.chronoshop.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.chronoshop.auth.service.UserService;
import com.chronoshop.domain.enums.Role;
import com.chronoshop.dto.PageResponse;
import com.chronoshop.dto.UserDtos.UpdateRoleRequest;
import com.chronoshop.dto.UserDtos.UserResponse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

  @Mock private UserService userService;

  private AdminUserController controller;

  @BeforeEach
  void setUp() {
    controller = new AdminUserController(userService);
  }

  private UserResponse sampleUser() {
    return new UserResponse(
        1L, "Petar", "Petrović", "kupac@chronoshop.rs", Role.CUSTOMER, true, LocalDateTime.now());
  }

  @Test
  void users_delegatesSearchToUserService() {
    Pageable pageable = PageRequest.of(0, 15);
    PageResponse<UserResponse> page =
        new PageResponse<>(java.util.List.of(sampleUser()), 0, 15, 1, 1, true);
    when(userService.search("petar", pageable)).thenReturn(page);

    PageResponse<UserResponse> result = controller.users("petar", pageable);

    assertThat(result).isSameAs(page);
    verify(userService).search("petar", pageable);
  }

  @Test
  void user_delegatesGetByIdToUserService() {
    UserResponse user = sampleUser();
    when(userService.getById(1L)).thenReturn(user);

    UserResponse result = controller.user(1L);

    assertThat(result).isSameAs(user);
  }

  @Test
  void updateRole_delegatesToUserService() {
    UserResponse updated =
        new UserResponse(1L, "Petar", "Petrović", "kupac@chronoshop.rs", Role.ADMIN, true, null);
    when(userService.updateRole(1L, Role.ADMIN)).thenReturn(updated);

    UserResponse result = controller.updateRole(1L, new UpdateRoleRequest(Role.ADMIN));

    assertThat(result.role()).isEqualTo(Role.ADMIN);
    verify(userService).updateRole(1L, Role.ADMIN);
  }

  @Test
  void setEnabled_delegatesToUserService() {
    UserResponse disabled =
        new UserResponse(
            1L, "Petar", "Petrović", "kupac@chronoshop.rs", Role.CUSTOMER, false, null);
    when(userService.setEnabled(1L, false)).thenReturn(disabled);

    UserResponse result = controller.setEnabled(1L, false);

    assertThat(result.enabled()).isFalse();
    verify(userService).setEnabled(1L, false);
  }

  @Test
  void deleteUser_delegatesToUserServiceAndReturnsNoContent() {
    ResponseEntity<Void> response = controller.deleteUser(1L);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    verify(userService).delete(1L);
  }
}
