package com.edutrack.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutrack.api.dao.RoleDao;
import com.edutrack.api.entity.Role;

@Service
public class RoleService {

	@Autowired
	private RoleDao roleDao;

	public Role getOrCreate(String name) {
		Role existing = roleDao.findByName(name);
		if (existing != null) return existing;
		Role role = new Role(name);
		return roleDao.save(role);
	}

	public Role findByName(String name) {
		return roleDao.findByName(name);
	}

	public Role updateInviteCode(String roleName, String inviteCode) {
		return roleDao.updateInviteCode(roleName, inviteCode);
	}

	public String getInviteCode(String roleName) {
		Role role = roleDao.findByName(roleName);
		return role != null ? role.getInviteCode() : null;
	}
}


