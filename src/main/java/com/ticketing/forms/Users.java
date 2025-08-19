package com.ticketing.forms;

import java.util.ArrayList;
import java.util.List;

public class Users {
	Long id;

	String firstName;

	String dept;

	public Users(Long id, String firstName, String dept) {
		super();
		this.id = id;
		this.firstName = firstName;
		this.dept = dept;
	}
	
	public Users() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getDept() {
		return dept;
	}

	public void setDept(String dept) {
		this.dept = dept;
	}

	public List<Users> getUsers(List<Object[]> usersObj) {
		List<Users> users = new ArrayList<>();

		for (Object[] user : usersObj) {
			Users newUser = new Users(Long.valueOf(user[0].toString()), user[1].toString(), user[2].toString());
			users.add(newUser);
		}
		
		return users;
	}
}