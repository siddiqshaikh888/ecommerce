package com.spring.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.spring.entity.Product;
import com.spring.entity.User;
import com.spring.repository.ProductRepository;
import com.spring.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class UserController {

	@Autowired
    private UserRepository userRepository;
	@Autowired
    private ProductRepository productRepository;
	@Autowired
	PasswordEncoder encoder;

	@GetMapping("/")
	public String homePage(Model model) {
		List<Product> product4 = productRepository.findTop4ByOrderByIdDesc();
		model.addAttribute("featuredProducts", product4);
		return "index";
	}

	@GetMapping("/register")
	public String registerPage(Model model) {
		model.addAttribute("user", new User());
		return "register";
	}

	@PostMapping("/register")
	public String registerUser(
			@Valid @ModelAttribute("user") User user,
	        BindingResult result,
	        Model model) {

	    // 1. Validation errors
	    if (result.hasErrors()) {
	        return "register";
	    }

	    // 2. Email already exists check
	    if (userRepository.findByEmail(user.getEmail()) != null) {
	        result.rejectValue("email", "error.user", "User with this email already exists");
	        return "register";
	    }

	    // 3. Save user
	    user.setPassword(encoder.encode(user.getPassword()));
	    userRepository.save(user);

	    model.addAttribute("success", "User registered successfully");
	    return "register";
	}

	
	@GetMapping("/login")
	public String loginPage(Model model) {
		model.addAttribute("login", new User());
		return "login";
	}
	
//	@PostMapping("/login")
//	public String doLogin(@ModelAttribute("login") User user, Model model, HttpSession session) {
//		User DBuser = userRepository.findByEmail(user.getEmail());
//		if(DBuser==null) {
//			model.addAttribute("noEmail", "No User found with this email");
//			return "login";
//		}
//		if(!DBuser.getPassword().equals(user.getPassword())) {
//			model.addAttribute("error", "Wrong Password");
//			return "login";
//		}
//			session.setAttribute("loggedUser", DBuser);
//			model.addAttribute("success", "Login Successfully");
//			
//			if(DBuser.getRole().equals("ADMIN")) {
//				return "redirect:/admin/dashboard";
//			}
//			else {
//			return "redirect:/";
//			}
//		}
	
	@GetMapping("logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}
	
	@GetMapping("/user/dashboard")
	public String userDashboard(Model model, HttpSession session) {
		Object user = session.getAttribute("loggedUser");
//		if(user==null) {
//			return "redirect:/login";
//		}
		model.addAttribute("user", user);
		return "dashboard";
	}
	
	@GetMapping("/user/edit")
	public String editPage(@RequestParam("id") int id, Model model) {
		User userDB = userRepository.findById(id).orElse(null);
		model.addAttribute("user", userDB);
		return "user-edit";
	}
	
	@PostMapping("/user/edit")
	public String saveEdit(@ModelAttribute("user") User user) {
		user.setPassword(encoder.encode(user.getPassword()));
		userRepository.save(user);
		return "dashboard";
	}
	
	}


