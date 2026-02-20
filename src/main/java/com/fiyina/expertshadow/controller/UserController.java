package com.fiyina.expertshadow.controller;

import com.fiyina.expertshadow.DTO.Request.ApplyAsExpertRequest;
import com.fiyina.expertshadow.DTO.Request.RegisterUserRequest;
import com.fiyina.expertshadow.model.User;
import com.fiyina.expertshadow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody @Valid RegisterUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @GetMapping
    public ResponseEntity<List<User>> getAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    // Guest applies to also become an expert
    @PostMapping("/{id}/apply-expert")
    public ResponseEntity<User> applyAsExpert(
            @PathVariable Long id,
            @RequestBody @Valid ApplyAsExpertRequest request
    ) {
        return ResponseEntity.ok(userService.applyAsExpert(id, request));
    }

    // Admin approves an expert application
    @PatchMapping("/{id}/approve")
    public ResponseEntity<User> approve(@PathVariable Long id) {
        return ResponseEntity.ok(userService.approveExpert(id));
    }

    // Admin rejects an expert application
    @PatchMapping("/{id}/reject")
    public ResponseEntity<User> reject(@PathVariable Long id) {
        return ResponseEntity.ok(userService.rejectExpert(id));
    }
}
