package com.spring.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.entity.CartItem;
import com.spring.entity.Order;
import com.spring.entity.OrderItems;
import com.spring.entity.User;
import com.spring.repository.OrderRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class OrderController {
	
	@Autowired
	OrderRepository orderRepository;
	
	
@PostMapping("/order/place")	
public String placeOrder(HttpSession session) {
	User user = (User)session.getAttribute("loggedUser");
	List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
	
	if(cart==null||user==null||cart.isEmpty()) {
		return "redirect:/cart?error=empty";
	}
	
	Order order = new Order();
	order.setUserId(user.getId());
	order.setOrderDate(LocalDateTime.now());
	order.setStatus("PENDING");
	
	double total = 0;
	 
	List<OrderItems> orderItems = new ArrayList<>();
	
	for(CartItem item:cart) {
		OrderItems oi = new OrderItems();
		oi.setProductName(item.getName());
		oi.setPrice(item.getPrice());
		oi.setQty(item.getQty());
		
		total+=oi.getPrice()*oi.getQty();
		orderItems.add(oi);
	}
	
	order.setTotalAmount(total);
	
	orderRepository.save(order);
	
	session.removeAttribute("cart");
	session.setAttribute("cartCount", 0);
	
	
	
	return "redirect:/order/success?id="+order.getId();
}

@GetMapping("/order/success")
public String orderSuccess(@RequestParam int id, Model model) {
	model.addAttribute("orderId", id);
	return "order-success";
}

@GetMapping("/user/order")
public String userOrder(HttpSession session, Model model) {
	User user = (User) session.getAttribute("loggedUser");
	List<Order> orders = orderRepository.findByUserId(user.getId());
	
	model.addAttribute("orders", orders);
	return "user-order";
	
}

@GetMapping("/admin/orders")
public String adminOrders(Model model) {
    List<Order> orders = orderRepository.findAll();
    model.addAttribute("orders", orders);
    return "admin-orders";
}
@PostMapping("/admin/order/status")
public String updateStatus(@RequestParam int id, @RequestParam String status) {
    Order order = orderRepository.findById(id).orElse(null);
    
    if(order != null){
        order.setStatus(status);
        orderRepository.save(order);
    }
    return "redirect:/admin/orders";
}
@PostMapping("/admin/order/update-status")
public String updateOrderStatus(
        @RequestParam Integer orderId,
        @RequestParam String status) {

    Order order = orderRepository.findById(orderId).orElseThrow();
    order.setStatus(status);
    orderRepository.save(order);

    return "redirect:/admin/orders";
}


}
