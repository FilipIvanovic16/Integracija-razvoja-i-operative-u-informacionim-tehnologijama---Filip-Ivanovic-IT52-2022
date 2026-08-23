package com.chronoshop.auth.controller;

import com.chronoshop.auth.service.UserService;
import com.chronoshop.dto.PageResponse;
import com.chronoshop.dto.UserDtos.UpdateRoleRequest;
import com.chronoshop.dto.UserDtos.UserResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Administratorski uvid u korisnike (upravljanje ulogom i aktivacijom naloga). */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

  private final UserService userService;

  public AdminUserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping
  public PageResponse<UserResponse> users(
      @RequestParam(required = false) String q,
      @PageableDefault(size = 15, sort = "createdAt") Pageable pageable) {
    return userService.search(q, pageable);
  }

  @GetMapping("/{id}")
  public UserResponse user(@PathVariable Long id) {
    return userService.getById(id);
  }

  @PutMapping("/{id}/role")
  public UserResponse updateRole(
      @PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
    return userService.updateRole(id, request.role());
  }

  @PutMapping("/{id}/enabled")
  public UserResponse setEnabled(@PathVariable Long id, @RequestParam boolean value) {
    return userService.setEnabled(id, value);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    userService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
