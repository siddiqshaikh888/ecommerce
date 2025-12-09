package com.spring.controller;
import com.spring.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.spring.entity.Product;
import com.spring.entity.User;


@Controller
public class ProductController {

	@Autowired
    ProductRepository productRepository;

	@GetMapping("/admin/add-product")
	public String addProductPage(Model model) {
		model.addAttribute("product", new Product());
		return "add-product";
	}
	
	@PostMapping("/admin/add-product")
	public String addProduct(@ModelAttribute("product") Product product,
	                         @RequestParam("productImage") MultipartFile file, HttpSession session) {
		
		User admin = (User) session.getAttribute("loggedUser");
		product.setAddedBy(admin);
		
		
	    try {
	        // Correct path
	        String uploadPath = "C:/ecommerce/uploads/";

	        // Create folder if not exists
	        File directory = new File(uploadPath);
	        if (!directory.exists()) {
	            directory.mkdirs();
	        }

	        // Save uploaded file
	        if (!file.isEmpty()) {
	            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
	            File saveFile = new File(uploadPath + fileName);

	            file.transferTo(saveFile);  // save image to folder

	            product.setImage(fileName);  // store filename in DB
	        }

	        productRepository.save(product);

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return "redirect:/products";
	}


	
	@GetMapping("/products")
	public String allProducts(Model model) {
		model.addAttribute("products", productRepository.findAll());
		return "products";
	}
	
	@GetMapping("/admin/update-product")
	public String updateProductPage(@RequestParam("id") int id, Model model) {
		 Product productById = productRepository.findById(id).orElse(null);
		if(productById==null) {
			model.addAttribute("error", "product not found");
			return "redirect:/admin/products";
		}
		model.addAttribute("product", productById);
		return "update-product";
	}
	
	@PostMapping("/admin/update-product")
	public String updateProduct(@ModelAttribute("product") Product product,
	                            @RequestParam("productImage") MultipartFile file) {

	    try {
	        String uploadPath = "C:/ecommerce/uploads/";

	        // Create folder if not exists
	        File directory = new File(uploadPath);
	        if (!directory.exists()) {
	            directory.mkdirs();
	        }

	        // Fetch existing product to get old image
	        Product oldProduct = productRepository.findById(product.getId()).orElse(null);

	        if (oldProduct == null) {
	            return "redirect:/admin/products";
	        }

	        // If new image uploaded → save it
	        if (!file.isEmpty()) {
	            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
	            File saveFile = new File(uploadPath + fileName);
	            file.transferTo(saveFile);  // save new image

	            product.setImage(fileName);  // update image in DB
	        } else {
	            // No new image → keep the old image
	            product.setImage(oldProduct.getImage());
	        }

	        productRepository.save(product);

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return "redirect:/products";
	}
	
	
	@GetMapping("/product-details")
	public String productDetailsPage(@RequestParam int id, Model model) {
		Product byId = productRepository.findById(id).orElse(null);
		if(byId==null) {
			model.addAttribute("error", "No Product Found with ID : "+id);
		}
		model.addAttribute("product", byId);
		
		return "product-details";
	}
	
	@GetMapping("/admin/manage-products")
	public String manageProductPage(Model model, HttpSession session) {
		User admin = (User) session.getAttribute("loggedUser");
		List<Product> products = productRepository.findByAddedBy(admin);
		model.addAttribute("products", products);
		return "manage-products";
	}
	

	
	
}
