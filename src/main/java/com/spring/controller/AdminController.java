package com.spring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.spring.repository.ProductRepository;
import com.spring.repository.UserRepository;

@Controller
public class AdminController {
	
	@Autowired
	ProductRepository productRepository;
	
	@Autowired
	UserRepository userRepository;
	
@GetMapping("/admin/dashboard")
public String adminDashBoardPage(Model model) {
	
	long productCount = productRepository.count();
	long userCount = userRepository.count();
	
	model.addAttribute("products", productCount);
	model.addAttribute("users", userCount);
	return "admin-dashboard";
}
}
