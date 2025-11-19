package com.edutrack.api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import com.edutrack.api.entity.Role;
import com.edutrack.api.service.RoleService;

import java.util.Map;

@RestController
@RequestMapping("/roles")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175", "http://localhost:5176", "http://localhost:5177", "http://localhost:4200"})
public class RoleController {

	@Autowired
	private RoleService roleService;

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/faculty-code")
	public ResponseEntity<?> getFacultyCode() {
		String code = roleService.getInviteCode("FACULTY");
		return ResponseEntity.ok(Map.of("code", code != null ? code : ""));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/faculty-code")
	public ResponseEntity<?> updateFacultyCode(@RequestBody FacultyCodeRequest request) {
		if (request == null || !StringUtils.hasText(request.getCode())) {
			return ResponseEntity.badRequest().body("Faculty code must not be empty.");
		}
		Role updated = roleService.updateInviteCode("FACULTY", request.getCode().trim());
		if (updated == null) {
			return ResponseEntity.status(500).body("Failed to update faculty code.");
		}
		return ResponseEntity.ok(Map.of("message", "Faculty code updated successfully.", "code", updated.getInviteCode()));
	}

	public static class FacultyCodeRequest {
		private String code;

		public String getCode() {
			return code;
		}

		public void setCode(String code) {
			this.code = code;
		}
	}
}


