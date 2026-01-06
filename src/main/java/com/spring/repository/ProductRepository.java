package com.spring.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.entity.Product;
import com.spring.entity.User;

public interface ProductRepository extends JpaRepository<Product, Integer>{
	
	List<Product> findTop4ByOrderByIdDesc();
	List<Product> findByAddedBy(User user);
	Page<Product> findAll(Pageable pageable);
	long countByAddedBy(User admin);


}
