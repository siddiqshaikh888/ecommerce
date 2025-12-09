package com.spring.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.spring.entity.CartItem;
import com.spring.entity.Product;
import com.spring.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CartController {

    @Autowired
    ProductRepository productRepository;

    // ADD TO CART
    @GetMapping("/cart/add")
    public String addToCart(@RequestParam("productId") int id, HttpSession session) {

        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return "redirect:/?error=ProductNotFound";
        }

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }

        // check if already exists
        CartItem existing = null;
        for (CartItem item : cart) {
            if (item.getProductId() == id) {
                existing = item;
            }
        }

        if (existing != null) {
            existing.setQty(existing.getQty() + 1);
        } else {
            cart.add(new CartItem(
                    product.getId(),
                    product.getName(),
                    product.getImage(),
                    product.getPrice(),
                    product.getDescription(),
                    1
            ));
        }

        session.setAttribute("cart", cart);
        session.setAttribute("cartCount", cart.size());

        return "redirect:/";
    }

    // REMOVE ITEM FROM CART
    @GetMapping("/cart/remove/{id}")
    public String removeItem(@PathVariable int id, HttpSession session) {

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        if (cart != null) {
            cart.removeIf(item -> item.getProductId() == id);
        }

        // update cart count correctly
        session.setAttribute("cart", cart);
        session.setAttribute("cartCount", cart != null ? cart.size() : 0);

        return "redirect:/cart";
    }

    // CART PAGE
    @GetMapping("/cart")
    public String cartPage(HttpSession session, Model model) {

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }

        double total = 0;
        for (CartItem item : cart) {
            total += item.getPrice() * item.getQty();
        }

        model.addAttribute("cart", cart);
        model.addAttribute("total", total);

        return "cart";
    }
}
