package com.ticketing.serviceimpl;

import com.ticketing.model.Department;
import com.ticketing.model.Role;
import com.ticketing.model.User;
import com.ticketing.repository.DepartmentRepository;
import com.ticketing.repository.RoleRepository;
import com.ticketing.repository.UserRepository;
import com.ticketing.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;

@Service("userService")
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private DepartmentRepository departmentRepository;

	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;

	@Override
	public User findUserByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	@Override
	public boolean findRoleByUser(String role, User user) {
		return user.getRoles().contains(roleRepository.findByRole(role));
	}

	@Override
	public boolean isAdmin(User user) {
		return user.getRoles().contains(roleRepository.findByRole("ADMIN"));
	}

	@Override
	public boolean isUser(User user) {
		return user.getRoles().contains(roleRepository.findByRole("USER"));
	}

	@Override
	public boolean isMis(User user) {
		Department department = departmentRepository.findByDepartmentName("MIS");
		if (user.getDepartment() != null 
				&& user.getDepartment().getDepartmentName() != null
				&& department.getDepartmentName() != null
				&& user.getDepartment().getDepartmentName().equals(department.getDepartmentName())) {
			return true;
		}
		return false;
	}


	@Override
	public void saveUser(User user) {
		user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
		user.setActive(1);
		Role userRole = roleRepository.findByRole("USER");
		user.setRoles(new HashSet<Role>(Arrays.asList(userRole)));
		userRepository.save(user);
	}

}
