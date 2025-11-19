package com.edutrack.api.controller;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edutrack.api.entity.User;
import com.edutrack.api.entity.Role;
import com.edutrack.api.model.AuthResponse;
import com.edutrack.api.model.LoginRequest;
import com.edutrack.api.model.RegisterRequest;
import com.edutrack.api.security.JwtUtil;
import com.edutrack.api.service.UserService;
import com.edutrack.api.service.StudentService;
import com.edutrack.api.service.RoleService;

import java.util.Locale;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175", "http://localhost:5176", "http://localhost:5177", "http://localhost:4200"})
public class AuthController {

	@Autowired
	private UserService userService;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private RoleService roleService;
	@Autowired
	private StudentService studentService;

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
		try {
			String requestedRole = req.getRoleName() != null ? req.getRoleName().toUpperCase(Locale.ROOT) : "STUDENT";
			if ("ADMIN".equals(requestedRole)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Self-registration as ADMIN is not allowed.");
			}
			if (!"FACULTY".equals(requestedRole) && !"STUDENT".equals(requestedRole)) {
				requestedRole = "STUDENT";
			}

			if ("FACULTY".equals(requestedRole)) {
				String expectedCode = roleService.getInviteCode("FACULTY");
				if (expectedCode == null || expectedCode.isBlank()) {
					return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body("Faculty invite code is not configured. Please contact an administrator.");
				}
				String providedCode = req.getFacultyCode() != null ? req.getFacultyCode().trim() : "";
				if (!expectedCode.equals(providedCode)) {
					return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid faculty invite code.");
				}
			}

			User user = new User();
			user.setUsername(req.getUsername());
			user.setPassword(req.getPassword());
			user.setFirstName(req.getFirstName());
			user.setLastName(req.getLastName());
			user.setEmail(req.getEmail());
			Role role = roleService.getOrCreate(requestedRole);
			user.setRole(role);
			user.setEnabled(true);

			User created = userService.registerUser(user);
			if (created == null) {
				return ResponseEntity.badRequest().body("Username already exists or registration failed");
			}
			// If the registered user is a STUDENT, ensure a Student entity exists for attendance flows
			if ("STUDENT".equalsIgnoreCase(created.getRole().getName())) {
				final String fullName = (created.getFirstName() != null ? created.getFirstName() : "") +
					((created.getLastName() != null && !created.getLastName().isEmpty()) ? " " + created.getLastName() : "");
				studentService.createIfMissing(fullName.trim().isEmpty() ? created.getUsername() : fullName, created.getEmail());
			}
			String token = jwtUtil.generateToken(created.getUsername(), created.getRole().getName());
			return ResponseEntity.ok(new AuthResponse(token, created.getUsername(), created.getRole().getName()));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("Registration failed: " + e.getMessage());
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest req) {
		User user = userService.loginUser(req);
		if (user == null) {
			return ResponseEntity.status(401).body("Invalid credentials");
		}
		String token = jwtUtil.generateToken(user.getUsername(), user.getRole().getName());
		return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole().getName()));
	}

	@GetMapping("/health")
	public ResponseEntity<?> health() {
		return ResponseEntity.ok().body("{\"status\":\"ok\",\"message\":\"Backend is running\"}");
	}

	@GetMapping("/me")
	public ResponseEntity<?> me(@RequestHeader("Authorization") String authHeader) {
		String token = authHeader != null && authHeader.startsWith("Bearer ") ? authHeader.substring(7) : null;
		if (token == null) return ResponseEntity.status(401).build();
		String username = jwtUtil.extractUsername(token);
		User user = userService.getUserByName(username);
		if (user == null) return ResponseEntity.status(404).build();
		return ResponseEntity.ok(user);
	}
}
