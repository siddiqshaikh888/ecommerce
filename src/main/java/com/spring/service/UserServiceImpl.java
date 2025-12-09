package com.spring.service;

import org.springframework.beans.factory.annotation.Autowired;

import com.spring.repository.UserRepository;

public class UserServiceImpl implements UserService{
	
	@Autowired
	UserRepository userRepository;


}
