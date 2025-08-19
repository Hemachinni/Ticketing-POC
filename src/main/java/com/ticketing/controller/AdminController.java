package com.ticketing.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import com.ticketing.forms.Users;
import com.ticketing.model.Department;
import com.ticketing.model.Role;
import com.ticketing.model.User;
import com.ticketing.repository.DepartmentRepository;
import com.ticketing.repository.RoleRepository;
import com.ticketing.repository.UserRepository;
import com.ticketing.service.UserService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;


    @ModelAttribute("loggedInUser")
    public User populateUserDetails(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User loggedInUser = userService.findUserByEmail(auth.getName());
        model.addAttribute("isUser", userService.isUser(loggedInUser));
        model.addAttribute("isAdmin", userService.isAdmin(loggedInUser));
    	model.addAttribute("isMis", userService.isMis(loggedInUser));
        return loggedInUser;
    }

    @RequestMapping(value = "")
    public String adminConsole(Model model, @ModelAttribute User loggedInUser){

        List<User> allUsers = userRepository.findAll();

        model.addAttribute("allUsers", allUsers);

        return "admin/users";
    }

    @RequestMapping(value = "create", method = RequestMethod.GET)
    public String create(Model model, @ModelAttribute User loggedInUser){

        populateUserDetails(model);
        model.addAttribute("userName", loggedInUser.getFirstName() + " " + loggedInUser.getLastName());  
       List<User> allUsers = userRepository.findMisAndAdminUsers();	
       List<Department> departments =  departmentRepository.findAll();
       model.addAttribute("allUsers", allUsers);
        model.addAttribute("department", departments.get(0));

        return "admin/create";
    }

    @RequestMapping(value = "create", method = RequestMethod.POST)
    public String createNewAccount(Model model, @Valid User user, BindingResult bindingResult){
        User exists = userService.findUserByEmail(user.getEmail());

        if(exists != null){
            bindingResult.rejectValue("email", "error.user", "This email already exists!");
        }
        if(bindingResult.hasErrors()){
        	List<User> allUsers = userRepository.findMisAndAdminUsers();
        	 model.addAttribute("allUsers", allUsers);
            return "admin/create";
        } else {
            char firstInitial = user.getFirstName().charAt(0);
            user.setUsername((firstInitial + user.getLastName()).toLowerCase());
            Department department = departmentRepository.findById(user.getUserDepartmentId());
            user.setDepartment(department);
            userService.saveUser(user);
            model.addAttribute("msg","User registered successfully");
            model.addAttribute("user", new User());
            return "redirect:/admin/users";
        }
    }

    @RequestMapping(value = "users")
    public String manageUsers(Model model){

        List<User> allUsers = userRepository.findAll();

        model.addAttribute("allUsers", allUsers);

        return "admin/users";
    }

    @PostMapping(value = "users/add-role/{id}")
    public String addUserRoles(Model model, @PathVariable("id") int id){
        User user = userRepository.findById(id);
        Set<Role> userRoles = user.getRoles();
        userRoles.addAll(Arrays.asList(new Role[] {roleRepository.findById(3)}));
        userRepository.save(user);
        return "redirect:/admin/users";
    }
    
    @RequestMapping(value = "departmentName/{id}")
    public String getDepartment(Model model, @PathVariable("id") int id){

    	User user = userRepository.findById(id);
    	model.addAttribute("department", user.getDepartment());
    	System.out.println("depart name "+user.getDepartment().getDepartmentName());
        return "admin/users";
    }

}