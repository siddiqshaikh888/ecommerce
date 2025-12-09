package com.spring.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.spring.entity.User;
import com.spring.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalSessionUser {

    @Autowired
    UserRepository userRepository;

    @ModelAttribute
    public void addUserToSession(Authentication auth, HttpSession session) {
        if (auth != null && session.getAttribute("loggedUser") == null) {
            
            String email = auth.getName(); // Logged-in user's email
            
            User user = userRepository.findByEmail(email);
            
            session.setAttribute("loggedUser", user);
        }
    }
}
