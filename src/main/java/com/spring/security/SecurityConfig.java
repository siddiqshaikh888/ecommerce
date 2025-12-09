package com.spring.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.spring.entity.User;
import com.spring.repository.UserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	UserRepository userRepository;
	
	@Bean
	public SecurityFilterChain customSecurity(HttpSecurity http) throws Exception {
		http.csrf(csrf->csrf.disable()).authorizeHttpRequests(auth -> auth.requestMatchers("/","/login","/register","/products","/product-details","/uploads/**","cart/**").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.requestMatchers("/user/**").hasAnyRole("ADMIN","USER")
				.anyRequest().authenticated())
				.formLogin(form->form.loginPage("/login")
						.loginProcessingUrl("/doLogin")
						.usernameParameter("email")
						.passwordParameter("password")
						.defaultSuccessUrl("/", true)
						.failureUrl("/login?error=true"))
				.logout(logout->logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/"));
		return http.build();
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
}
