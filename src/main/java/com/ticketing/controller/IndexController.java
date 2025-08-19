package com.ticketing.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import com.ticketing.model.User;
import com.ticketing.repository.TicketRepository;
import com.ticketing.service.UserService;

@Controller
public class IndexController {

    @Autowired
    UserService userService;

    @Autowired
    TicketRepository ticketRepository;
    
    @ModelAttribute("loggedInUser")
    public User populateUserDetails(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User loggedInUser = userService.findUserByEmail(auth.getName());
        return loggedInUser;
    }

    @RequestMapping(value = "")
    public ModelAndView index(Model model, @ModelAttribute("loggedInUser") User loggedInUser, HttpServletRequest request){

    	return new ModelAndView("redirect:/ticket/all");

    }

    @RequestMapping(value = "login", method = RequestMethod.GET)
    public String login(Model model){
        model.addAttribute("title", "login");
//        User adminExists = userService.findUserByEmail("admin@admin.com");
//
//        if(adminExists == null){
//            User admin = new User();
//            admin.setFirstName("admin");
//            admin.setLastName("admin");
//            admin.setEmail("admin@admin.com");
//            admin.setPassword("admin");
//            userService.saveUser(admin);
//        }
//
//        System.out.println(adminExists.getPassword());

        return "login";
    }


}
