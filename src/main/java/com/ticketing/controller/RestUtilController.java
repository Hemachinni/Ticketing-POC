package com.ticketing.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ticketing.model.Department;
import com.ticketing.model.User;
import com.ticketing.repository.DepartmentRepository;
import com.ticketing.repository.UserRepository;

@RestController
@RequestMapping("/rest")
public class RestUtilController {
	
	 @Autowired
	    private UserRepository userRepository;
	 
	 @Autowired
	 private DepartmentRepository departmentRepository;
	
	 @GetMapping(value = "departmentName/{id}")
	    public Department getDepartment(@PathVariable("id") int id){
	    	User user = userRepository.findById(id);
	    	System.out.println("depart name "+user.getDepartment().getDepartmentName());
	        return user.getDepartment();
	    }

}
