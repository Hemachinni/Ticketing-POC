package com.ticketing.service;

import com.ticketing.model.User;

public interface UserService {

    User findUserByEmail(String email);

    boolean findRoleByUser(String role, User user);

    boolean isAdmin(User user);

    boolean isUser(User user);
    
    boolean isMis(User user);

    
    void saveUser(User user);

}
