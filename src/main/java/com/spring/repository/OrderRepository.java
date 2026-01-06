package com.spring.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.spring.entity.Order;
import com.spring.entity.User;

public interface OrderRepository extends JpaRepository<Order, Integer> {
List<Order> findByUserId(Integer userId);
}
